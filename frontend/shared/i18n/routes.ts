export const localizedRoutes = {
  "/": { vi: "/vi", en: "/en" },
  "/khoa-hoc": { vi: "/vi/khoa-hoc", en: "/en/courses" },
  "/hoc-phi": { vi: "/vi/hoc-phi", en: "/en/tuition" },
  "/ve-chung-toi": { vi: "/vi/ve-chung-toi", en: "/en/about-us" },
  "/lo-trinh": { vi: "/vi/lo-trinh", en: "/en/learning-journey" },
} as const;

export type Locale = "vi" | "en";
export type BaseRoute = keyof typeof localizedRoutes;

export function baseRoute(pathname: string): BaseRoute | undefined {
  const withoutLocale = pathname.replace(/^\/(?:vi|en)(?=\/|$)/, "") || "/";
  return (Object.entries(localizedRoutes) as [BaseRoute, { vi: string; en: string }][])
    .find(([base, routes]) => withoutLocale === base || pathname === routes.vi || pathname === routes.en)?.[0];
}

export function localizedPath(pathname: string, locale: Locale): string {
  const base = baseRoute(pathname);
  return base ? localizedRoutes[base][locale] : localizedRoutes["/"][locale];
}

export function localizedHref(href: string, locale: Locale): string {
  if (!href.startsWith("/")) return href;
  const match = href.match(/^([^?#]*)(.*)$/);
  if (!match || !baseRoute(match[1])) return href;
  let suffix = match[2];
  if (baseRoute(match[1]) === "/ve-chung-toi") {
    suffix = suffix.replace(/#(?:thong-tin|information)$/, locale === "en" ? "#information" : "#thong-tin");
  }
  return localizedPath(match[1], locale) + suffix;
}
