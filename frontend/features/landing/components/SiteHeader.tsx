"use client";

import { useEffect, useRef } from "react";
import Link from "next/link";
import Image from "next/image";
import { useLanguage } from "@/shared/i18n/LanguageProvider";
import { localizedHref } from "@/shared/i18n/routes";

const mainLinks = [
  { href: "/", label: "Trang chủ" },
  { href: "/khoa-hoc", label: "Khóa học" },
  { href: "/hoc-phi", label: "Học phí" },
  { href: "/ve-chung-toi", label: "Về chúng tôi" },
];

const exploreLinks = [
  { href: "/lo-trinh", label: "Lộ trình học" },
  { href: "/ve-chung-toi#thong-tin", label: "Đội ngũ & cơ sở" },
  { href: "/#cam-nhan", label: "Kết quả học viên" },
  { href: "/hoc-phi#faq", label: "Câu hỏi thường gặp" },
];

export function SiteHeader() {
  const menu = useRef<HTMLDialogElement>(null);
  const { language, setLanguage } = useLanguage();

  useEffect(() => {
    const desktop = window.matchMedia("(min-width: 64rem)");
    function closeOnDesktop() {
      if (desktop.matches) menu.current?.close();
    }
    desktop.addEventListener("change", closeOnDesktop);
    return () => desktop.removeEventListener("change", closeOnDesktop);
  }, []);

  return (
    <header className="relative z-[3] mx-auto flex w-[min(1180px,calc(100%-32px))] items-center gap-3 py-2 text-[#14284b] sm:w-[min(1180px,calc(100%-40px))] lg:min-h-[84px] lg:gap-5 lg:py-3">
      <button
        type="button"
        aria-label="Mở menu"
        aria-haspopup="dialog"
        aria-controls="mobile-menu"
        onClick={() => menu.current?.showModal()}
        className="order-last ml-auto grid size-11 shrink-0 place-items-center rounded-xl border-2 border-[#14284b] bg-[#ffc93c] shadow-[2px_3px_0_#14284b] lg:hidden"
      >
        <svg aria-hidden="true" width="22" height="22" viewBox="0 0 24 24" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
          <path d="M3 5h18M3 12h18M3 19h18" />
        </svg>
      </button>
      <dialog
        ref={menu}
        id="mobile-menu"
        aria-label="Điều hướng chính"
        onClick={(event) => {
          if (event.target === event.currentTarget) event.currentTarget.close();
        }}
        className="fixed inset-0 m-0 h-dvh max-h-none w-full max-w-none overflow-hidden bg-transparent p-0 text-[#14284b] backdrop:bg-[#14284b]/50 [html:has(&:open)]:overflow-hidden"
      >
        <nav className="h-full w-[min(85vw,320px)] overflow-y-auto overscroll-contain border-r-2 border-[#14284b] bg-[#fff8ec] p-5 text-sm font-extrabold motion-safe:transition-transform motion-safe:duration-250 motion-safe:starting:-translate-x-full [&_a]:flex [&_a]:min-h-11 [&_a]:items-center [&_a]:rounded-xl [&_a]:px-3 [&_a:hover]:bg-[#cfe8ff]">
          <div className="mb-4 flex items-center justify-between border-b-2 border-[#14284b] pb-3">
            <span className="font-display text-2xl">Menu</span>
            <button type="button" aria-label="Đóng menu" onClick={() => menu.current?.close()} className="size-11 rounded-xl border-2 border-[#14284b] bg-white text-2xl">×</button>
          </div>
          {mainLinks.map(({ href, label }) => (
            <Link key={href} href={localizedHref(href, language)} onClick={() => menu.current?.close()}>{label}</Link>
          ))}
          <p className="mt-4 border-t border-[#14284b]/20 px-3 pt-5 pb-2 text-xs tracking-widest text-[#1d5fe0]">KHÁM PHÁ</p>
          {exploreLinks.map(({ href, label }) => (
              <Link key={href} href={localizedHref(href, language)} onClick={() => menu.current?.close()}>{label}</Link>
          ))}
        </nav>
      </dialog>
      <Link href={localizedHref("/", language)} className="inline-flex min-w-0 items-center gap-2 text-inherit sm:gap-[10px] xl:shrink-0" aria-label="Lộ Trình — Trang chủ">
        <span data-logo-dock-target className="grid h-[46px] w-[46px] shrink-0 place-items-center overflow-hidden rounded-full border-[2.5px] border-[#14284b] bg-white shadow-[2px_3px_0_#14284b] max-[700px]:h-10 max-[700px]:w-10">
          <Image className="h-full w-full rounded-full object-cover" src="/logo.png" alt="" width={40} height={40} priority />
        </span>
        <span className="grid min-w-0 gap-1 leading-[1.2]"><strong className="font-display text-[13px] font-extrabold sm:text-lg xl:text-[20px]">TTGDNN VÀ SÁT HẠCH LÁI XE</strong><small className="font-extrabold text-[8px] leading-relaxed tracking-[.04em] text-[#4f6285] sm:text-[10px] sm:tracking-[.08em]">TỈNH BÀ RỊA - VŨNG TÀU</small></span>
      </Link>
      <nav className="ml-auto hidden items-center gap-2 text-[13px] font-extrabold text-[#344664] lg:flex xl:gap-5" aria-label="Điều hướng chính">
        {mainLinks.map(({ href, label }) => (
          <Link key={href} className="inline-flex min-h-11 items-center px-2 hover:text-[#1d5fe0]" href={localizedHref(href, language)}>{label}</Link>
        ))}
        <details className="relative">
          <summary className="flex min-h-11 cursor-pointer list-none items-center px-2 marker:hidden hover:text-[#1d5fe0]">Khám phá <span className="ml-[3px]">⌄</span></summary>
          <div className="absolute right-0 top-full z-[5] mx-auto grid w-[min(240px,calc(100vw-32px))] gap-1 rounded-2xl border-2 border-[#14284b] bg-[#fff8ec] p-[9px] shadow-[4px_5px_0_#14284b] sm:left-auto sm:mx-0 [&>a]:flex [&>a]:min-h-11 [&>a]:items-center">
            {exploreLinks.map(({ href, label }) => (
              <Link key={href} className="rounded-[9px] px-[10px] py-[9px] text-[12px] hover:bg-[#bdebd0]" href={localizedHref(href, language)}>{label}</Link>
            ))}
          </div>
        </details>
        <Link className="hidden min-h-11 items-center hover:text-[#1d5fe0] 2xl:inline-flex" href={localizedHref("/hoc-phi#tu-van", language)}>Tư vấn</Link>
      </nav>
      <button type="button" aria-label={language === "vi" ? "Switch to English" : "Switch to Vietnamese"} title={language === "vi" ? "English" : "Tiếng Việt"} onClick={() => setLanguage(language === "vi" ? "en" : "vi")} className="ml-auto inline-flex min-h-11 shrink-0 items-center gap-1 rounded-xl border-2 border-[#14284b] bg-white px-2.5 font-sans text-xs font-extrabold text-[#14284b] shadow-[2px_3px_0_#14284b] hover:bg-[#cfe8ff] focus-visible:outline-[3px] focus-visible:outline-[#1d5fe0] lg:ml-0">
        <svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c3 3 4 6 4 9s-1 6-4 9M12 3c-3 3-4 6-4 9s1 6 4 9"/></svg>
        {language.toUpperCase()}
      </button>
    </header>
  );
}
