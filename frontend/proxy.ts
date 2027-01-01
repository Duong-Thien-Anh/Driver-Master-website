import { NextRequest, NextResponse } from "next/server";
import { baseRoute, localizedPath, type Locale } from "./shared/i18n/routes";

export function proxy(request: NextRequest) {
  const { pathname } = request.nextUrl;
  if (pathname.startsWith("/api/") || pathname.startsWith("/_next/") || pathname.includes(".")) return NextResponse.next();
  if (pathname === "/robots.txt" || pathname === "/sitemap.xml") return NextResponse.next();

  const route = baseRoute(pathname);
  if (!route) return NextResponse.next();

  const explicitLocale: Locale | undefined = pathname === "/vi" || pathname.startsWith("/vi/") ? "vi" : pathname === "/en" || pathname.startsWith("/en/") ? "en" : undefined;
  const locale: Locale = explicitLocale ?? (request.cookies.get("site-locale")?.value === "en" ? "en" : "vi");
  const canonical = localizedPath(pathname, locale);
  if (pathname !== canonical) {
    const url = request.nextUrl.clone();
    url.pathname = canonical;
    return NextResponse.redirect(url);
  }

  const url = request.nextUrl.clone();
  url.pathname = route;
  const response = NextResponse.rewrite(url);
  response.cookies.set("site-locale", locale, { path: "/", sameSite: "lax", maxAge: 60 * 60 * 24 * 365 });
  return response;
}
