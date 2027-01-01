"use client";

import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { translations } from "./translations";
import { localizedHref } from "./routes";

export type Language = "vi" | "en";

const LanguageContext = createContext<{ language: Language; setLanguage: (language: Language) => void }>({ language: "vi", setLanguage: () => {} });

const originalText = new WeakMap<Text, string>();
const originalAttributes = new WeakMap<Element, Map<string, string>>();
const translatedAttributes = ["alt", "aria-label", "placeholder", "title", "content"];
const phrases = Object.entries(translations).sort((a, b) => b[0].length - a[0].length);

function translateText(value: string, language: Language): string {
  if (language === "vi") return value;
  const trimmed = value.trim();
  if (!trimmed) return value;
  const translated = translations[trimmed];
  if (translated) return value.replace(trimmed, translated);
  let result = value;
  for (const [source, target] of phrases) {
    if (source.length > 5 && result.includes(source)) result = result.replaceAll(source, target);
  }
  result = result.replaceAll(" tại ", " at ");
  return result.replace(/(\d{1,3}(?:\.\d{3})+)đ/g, (_match, number: string) => `VND ${number.replaceAll(".", ",")}`);
}

function localize(root: Node, language: Language) {
  const visit = (node: Node) => {
    if (node.nodeType === Node.TEXT_NODE) {
      const text = node as Text;
      const parent = text.parentElement;
      if (!parent || ["SCRIPT", "STYLE", "NOSCRIPT", "TEXTAREA"].includes(parent.tagName)) return;
      const original = originalText.get(text) ?? text.data;
      originalText.set(text, original);
      const next = translateText(original, language);
      if (text.data !== next) text.data = next;
      return;
    }
    if (node.nodeType !== Node.ELEMENT_NODE) return;
    const element = node as Element;
    const originals = originalAttributes.get(element) ?? new Map<string, string>();
    for (const name of translatedAttributes) {
      if (name === "content" && element.tagName !== "META") continue;
      const current = element.getAttribute(name);
      if (current === null) continue;
      const original = originals.get(name) ?? current;
      originals.set(name, original);
      const next = translateText(original, language);
      if (current !== next) element.setAttribute(name, next);
    }
    originalAttributes.set(element, originals);
    element.childNodes.forEach(visit);
  };
  visit(root);
}

export function LanguageProvider({ children }: { children: React.ReactNode }) {
  const [language, setLanguage] = useState<Language>("vi");

  useEffect(() => {
    const { pathname, search, hash } = window.location;
    const locale = pathname === "/en" || pathname.startsWith("/en/") ? "en" : "vi";
    const current = pathname + search + hash;
    const canonical = localizedHref(current, locale);
    if (canonical !== current) window.history.replaceState(window.history.state, "", canonical);
    if (locale === "en") queueMicrotask(() => setLanguage("en"));
  }, []);

  useEffect(() => {
    document.documentElement.lang = language;
    localize(document.head, language);
    localize(document.body, language);
    const observer = new MutationObserver((records) => {
      for (const record of records) {
        if (record.type === "characterData") {
          const node = record.target as Text;
          const old = originalText.get(node);
          const expected = old === undefined ? undefined : translateText(old, language);
          if (node.data !== expected) originalText.set(node, node.data);
          localize(node, language);
        } else if (record.type === "attributes") {
          const element = record.target as Element;
          const name = record.attributeName;
          if (name && translatedAttributes.includes(name)) {
            const originals = originalAttributes.get(element);
            const original = originals?.get(name);
            if (original !== undefined && element.getAttribute(name) !== translateText(original, language)) originals?.set(name, element.getAttribute(name) ?? "");
          }
          localize(element, language);
        } else {
          record.addedNodes.forEach((node) => localize(node, language));
        }
      }
    });
    observer.observe(document.body, { subtree: true, childList: true, characterData: true, attributes: true, attributeFilter: translatedAttributes });
    observer.observe(document.head, { subtree: true, childList: true, characterData: true, attributes: true, attributeFilter: translatedAttributes });
    return () => observer.disconnect();
  }, [language]);

  const value = useMemo(() => ({ language, setLanguage: (next: Language) => {
    const { pathname, search, hash } = window.location;
    window.location.assign(localizedHref(pathname + search + hash, next));
  } }), [language]);
  return <LanguageContext.Provider value={value}>{children}</LanguageContext.Provider>;
}

export function useLanguage() {
  return useContext(LanguageContext);
}
