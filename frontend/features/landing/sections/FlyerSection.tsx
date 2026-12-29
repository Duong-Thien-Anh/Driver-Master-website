"use client";

import Image from "next/image";
import { useRef, useState } from "react";

const filename = "To-roi-hoc-lai-xe-Thay-Tho";
const flyer = `/assets/${filename}.png`;
const alt = "Tờ rơi học lái xe của thầy Thọ với bảng học phí và thông tin liên hệ";

export function FlyerSection() {
  const preview = useRef<HTMLDialogElement>(null);
  const [feedback, setFeedback] = useState("");

  async function shareFlyer() {
    const url = new URL(flyer, window.location.origin).href;
    setFeedback("");
    if (navigator.share) {
      try {
        await navigator.share({ title: "Tờ rơi học lái xe của thầy Thọ", url });
        return;
      } catch (error) {
        if (error instanceof Error && error.name === "AbortError") return;
      }
    }
    try {
      await navigator.clipboard.writeText(url);
      setFeedback("Đã sao chép liên kết ảnh tờ rơi.");
    } catch {
      setFeedback("Bạn có thể tải ảnh PNG để gửi trực tiếp cho người thân.");
    }
  }

  return (
    <section aria-labelledby="flyer-heading" className="border-y-2 border-[#14284b] bg-[#cfe8ff] text-[#14284b]">
      <div className="mx-auto grid w-[min(1080px,calc(100%-40px))] items-center gap-9 py-12 md:grid-cols-[2fr_3fr] md:gap-12 md:py-16">
        <button
          type="button"
          aria-haspopup="dialog"
          onClick={() => preview.current?.showModal()}
          className="group relative mx-auto w-[min(100%,240px)] cursor-zoom-in -rotate-1 rounded-xl border border-[#14284b] bg-white p-2 shadow-[3px_8px_20px_#14284b30] motion-safe:transition-transform hover:rotate-0 md:w-[min(100%,290px)]"
        >
          <Image src={flyer} alt={alt} width={1080} height={1920} sizes="(min-width: 768px) 290px, 240px" className="h-auto w-full rounded-md" />
          <span className="absolute -bottom-4 left-1/2 inline-flex min-h-11 -translate-x-1/2 items-center gap-2 rounded-xl border-2 border-[#14284b] bg-white px-5 font-extrabold whitespace-nowrap shadow-[3px_3px_0_#14284b] group-hover:bg-[#ffc93c]">
            Xem lớn <span aria-hidden="true">⤢</span>
          </span>
        </button>
        <div>
          <span className="text-xs font-extrabold tracking-[.12em] text-[#1d5fe0]">CHIA SẺ &amp; LƯU TRỮ</span>
          <h2 id="flyer-heading" className="mt-3 max-w-[18ch] font-display text-[clamp(32px,4vw,50px)] leading-[1.08] font-extrabold tracking-[-.035em]">
            Lưu lại tờ rơi, dễ dàng gửi người thân.
          </h2>
          <p className="mt-4 max-w-[54ch] text-base leading-relaxed font-semibold text-[#344664]">
            Tải về bảng học phí và thông tin liên hệ của thầy Thọ dạng ảnh để gửi qua Zalo, Facebook hoặc bản PDF sắc nét để in ấn.
          </p>
          <div className="mt-6 flex flex-wrap gap-4 max-sm:flex-col [&_a]:inline-flex [&_a]:min-h-12 [&_a]:items-center [&_a]:justify-center [&_a]:gap-3 [&_a]:rounded-[14px] [&_a]:border-2 [&_a]:border-[#14284b] [&_a]:px-4 [&_a]:font-extrabold [&_a]:shadow-[3px_4px_0_#14284b]">
            <a href={flyer} download={`${filename}.png`} className="bg-[#ffc93c] hover:bg-[#ffe089]">
              Tải ảnh tờ rơi (PNG) <span aria-hidden="true">↓</span>
            </a>
            <a href={`/assets/${filename}.pdf`} download={`${filename}.pdf`} className="bg-white hover:bg-[#fff8ec]">
              Tải bản PDF <span aria-hidden="true">↓</span>
            </a>
          </div>
          <button type="button" onClick={shareFlyer} className="mt-3 min-h-11 cursor-pointer font-extrabold text-[#174fae] underline underline-offset-4">
            Chia sẻ tờ rơi
          </button>
          <p role="status" className="font-semibold">{feedback}</p>
        </div>
      </div>
      <dialog ref={preview} aria-label="Tờ rơi học lái xe của thầy Thọ" className="fixed m-auto max-h-[94dvh] w-[min(94vw,1080px)] max-w-none overflow-auto rounded-xl bg-white p-0 text-[#14284b] backdrop:bg-[#14284b]/80 [html:has(&:open)]:overflow-hidden">
        <form method="dialog" className="sticky top-0 flex items-center justify-between border-b-2 border-[#14284b] bg-[#fff8ec] px-4 py-2 font-extrabold">
          <a href={flyer} download={`${filename}.png`} className="inline-flex min-h-11 items-center">Tải ảnh tờ rơi ↓</a>
          <button className="min-h-11 cursor-pointer rounded-xl border-2 border-[#14284b] bg-[#ffc93c] px-4">Đóng ×</button>
        </form>
        <Image src={flyer} alt={alt} width={1080} height={1920} unoptimized className="h-auto w-full" />
      </dialog>
    </section>
  );
}
