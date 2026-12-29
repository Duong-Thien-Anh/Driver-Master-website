export function SloganSection() {
  return (
    <section aria-label="Phương châm giảng dạy" className="border-y-[3px] border-[#14284b] bg-[#14284b] px-4 py-8 sm:py-11">
      <h2 className="mx-auto flex max-w-[1180px] flex-wrap items-center justify-center gap-x-[.35em] gap-y-2 text-center font-display text-[clamp(24px,3.5vw,44px)] leading-[1.2] font-extrabold text-white">
        <span className="whitespace-nowrap text-[#ffc93c]">Tận tâm - An toàn</span>
        <span aria-hidden="true" className="hidden lg:inline">-</span>
        <span className="w-full lg:w-auto">Chất lượng</span>
        <span aria-hidden="true" className="hidden lg:inline">-</span>
        <span className="whitespace-nowrap text-[#ffc93c]">Hiệu quả - Tiết kiệm</span>
      </h2>
    </section>
  );
}
