"use client";

import { FormEvent, useEffect, useState } from "react";

type ContactLinks = {
  phone?: string;
  zalo?: string;
  email?: string;
  facebook?: string;
};

const circle = "absolute right-1 bottom-1 flex h-12 w-12 items-center justify-center rounded-full border-2 border-[#14284b] bg-white text-center font-sans text-xs font-extrabold text-[#14284b] shadow-[3px_4px_0_#14284b] transition-[opacity,transform] duration-200 hover:bg-[#ffc93c] focus-visible:outline-[3px] focus-visible:outline-[#1d5fe0] focus-visible:outline-offset-2";

export function ContactWidget({ links }: { links: ContactLinks }) {
  const [open, setOpen] = useState(false);
  const [showForm, setShowForm] = useState(false);
  const [status, setStatus] = useState<"idle" | "sending" | "success" | "error">("idle");
  const [message, setMessage] = useState("");

  useEffect(() => {
    if (!showForm) return;
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") setShowForm(false);
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [showForm]);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setStatus("sending");
    setMessage("");
    const form = event.currentTarget;
    const values = new FormData(form);
    try {
      const response = await fetch("/api/inquiries", {
        method: "POST",
        headers: { "content-type": "application/json" },
        body: JSON.stringify({
          name: values.get("name"),
          phone: values.get("phone"),
          notes: values.get("notes") || "Liên hệ qua popup website",
          license: "Tư vấn qua website",
          area: "Chưa cung cấp",
        }),
      });
      const result = await response.json();
      if (!response.ok) throw new Error(result.message || "Chưa gửi được thông tin. Vui lòng thử lại.");
      setStatus("success");
      setMessage("Đã gửi thông tin. Chúng tôi sẽ liên hệ bạn sớm.");
      form.reset();
    } catch (error) {
      setStatus("error");
      setMessage(error instanceof Error ? error.message : "Chưa gửi được thông tin. Vui lòng thử lại.");
    }
  }

  const channels = [
    { label: "Điện thoại", text: "☎", href: links.phone ? `tel:${links.phone}` : undefined, position: "translate(-2px,-76px)" },
    { label: "Zalo", text: "Zalo", href: links.zalo, position: "translate(-59px,-101px)" },
    { label: "Gmail", text: "✉", href: links.email ? `mailto:${links.email}` : undefined, position: "translate(-116px,-113px)" },
    { label: "Facebook", text: "f", href: links.facebook, position: "translate(-169px,-91px)" },
  ];

  return (
    <>
      <div className="fixed right-5 bottom-5 z-50 h-14 w-14 sm:right-7 sm:bottom-7" aria-label="Các kênh liên hệ">
        {channels.map(({ label, text, href, position }) => href ? (
          <a key={label} href={href} aria-label={label} title={label} target={href.startsWith("http") ? "_blank" : undefined} rel={href.startsWith("http") ? "noopener noreferrer" : undefined} tabIndex={open ? 0 : -1} aria-hidden={!open} className={`${circle} ${open ? "opacity-100" : "pointer-events-none opacity-0"}`} style={{ transform: open ? position : "translate(0,0)" }}>{text}</a>
        ) : (
          <span key={label} aria-label={`${label} chưa được cấu hình`} title={`${label} chưa được cấu hình`} aria-hidden={!open} className={`${circle} ${open ? "opacity-50" : "pointer-events-none opacity-0"}`} style={{ transform: open ? position : "translate(0,0)" }}>{text}</span>
        ))}
        <button type="button" aria-label="Liên hệ qua website" title="Liên hệ qua website" tabIndex={open ? 0 : -1} aria-hidden={!open} onClick={() => { setShowForm(true); setOpen(false); }} className={`${circle} ${open ? "opacity-100" : "pointer-events-none opacity-0"}`} style={{ transform: open ? "translate(-190px,-33px)" : "translate(0,0)" }}>Chat</button>
        <button type="button" aria-label={open ? "Đóng các kênh liên hệ" : "Mở các kênh liên hệ"} aria-expanded={open} onClick={() => setOpen(!open)} className="absolute right-0 bottom-0 flex h-14 w-14 items-center justify-center rounded-full border-[2.5px] border-[#14284b] bg-[#5ed3a8] text-2xl font-bold text-[#14284b] shadow-[4px_5px_0_#14284b] transition-transform hover:scale-105 focus-visible:outline-[3px] focus-visible:outline-[#1d5fe0] focus-visible:outline-offset-2">{open ? "×" : "✆"}</button>
      </div>

      {showForm && <div className="fixed inset-0 z-[60] flex items-center justify-center bg-[#14284b]/65 p-4" onMouseDown={(event) => { if (event.target === event.currentTarget) setShowForm(false); }}>
        <div role="dialog" aria-modal="true" aria-labelledby="contact-title" className="w-full max-w-md rounded-3xl border-[2.5px] border-[#14284b] bg-[#fff8ec] p-5 text-[#14284b] shadow-[7px_8px_0_#14284b] sm:p-7">
          <div className="flex items-start justify-between gap-4"><div><span className="text-xs font-extrabold tracking-widest text-[#1d5fe0]">LIÊN HỆ TRỰC TIẾP</span><h2 id="contact-title" className="mt-2 font-display text-2xl font-extrabold">Để lại lời nhắn</h2></div><button type="button" aria-label="Đóng popup liên hệ" onClick={() => setShowForm(false)} className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full border-2 border-[#14284b] bg-white text-xl focus-visible:outline-[3px] focus-visible:outline-[#1d5fe0]">×</button></div>
          <p className="mt-2 text-sm font-semibold text-[#4f6285]">Chúng tôi sẽ gọi lại để tư vấn cho bạn.</p>
          <form onSubmit={submit} className="mt-5 grid gap-3">
            <label className="grid gap-1 text-sm font-bold">Họ và tên *<input name="name" required minLength={2} maxLength={100} autoComplete="name" className="min-h-11 rounded-xl border-2 border-[#14284b] bg-white px-3 font-semibold focus-visible:outline-[3px] focus-visible:outline-[#1d5fe0]" /></label>
            <label className="grid gap-1 text-sm font-bold">Số điện thoại *<input name="phone" required type="tel" inputMode="tel" autoComplete="tel" className="min-h-11 rounded-xl border-2 border-[#14284b] bg-white px-3 font-semibold focus-visible:outline-[3px] focus-visible:outline-[#1d5fe0]" /></label>
            <label className="grid gap-1 text-sm font-bold">Lời nhắn<textarea name="notes" maxLength={1000} rows={3} className="rounded-xl border-2 border-[#14284b] bg-white p-3 font-semibold focus-visible:outline-[3px] focus-visible:outline-[#1d5fe0]" /></label>
            <button type="submit" disabled={status === "sending"} className="mt-1 min-h-11 rounded-xl border-2 border-[#14284b] bg-[#ffc93c] px-4 font-extrabold shadow-[3px_4px_0_#14284b] disabled:opacity-60">{status === "sending" ? "Đang gửi…" : "Gửi lời nhắn"}</button>
            {message && <p role="status" className={`m-0 rounded-xl p-3 text-sm font-bold ${status === "success" ? "bg-[#bdebd0]" : "bg-[#ffb8a8]"}`}>{message}</p>}
          </form>
        </div>
      </div>}
    </>
  );
}
