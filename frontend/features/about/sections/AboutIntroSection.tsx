import { employer, instructor } from "@/shared/seo";

export function AboutIntroSection() {
  return (
    <header className="mb-[34px] max-w-[790px] max-[680px]:mb-[25px]">
      <span className="inline-block font-sans text-xs font-extrabold tracking-[.12em] text-[#1d5fe0]">VỀ CHÚNG TÔI</span>
      <h1 className="my-[10px] mb-3 font-['Baloo_2',var(--font-display),sans-serif] text-[clamp(42px,6vw,68px)] leading-[.98] font-extrabold tracking-[-.045em] max-[680px]:text-[clamp(34px,10vw,55px)]">Vững kỹ năng.<br />Vững hành trình.</h1>
      <p className="m-0 max-w-[650px] font-sans text-base leading-[1.7] font-semibold text-[#4f6285] max-[680px]:text-sm">
        Thầy {instructor} hiện là giáo viên dạy lái xe tại <strong>{employer}</strong>. Trong mỗi buổi học, thầy hướng dẫn học viên cách quan sát và xử lý tình huống để tự tin hơn khi lái xe.
      </p>
    </header>
  );
}
