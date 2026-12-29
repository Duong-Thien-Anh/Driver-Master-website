import Image from "next/image";
import Link from "next/link";

const photos = [
  {
    src: "/About_Us_1.jpg",
    alt: "Người hướng dẫn đứng cạnh xe ô tô tập lái tại sân tập",
    title: "Đồng hành trên từng buổi học",
    description: "Học lái xe bắt đầu từ sự hướng dẫn gần gũi và những thao tác vững vàng.",
  },
  {
    src: "/About_Us_2.jpg",
    alt: "Dàn xe ô tô tập lái đỗ tại khu vực đào tạo",
    title: "Không gian thực hành ô tô",
    description: "Làm quen với xe và rèn luyện kỹ năng trong môi trường thực tế.",
  },
  {
    src: "/About_Us_3.jpg",
    alt: "Xe máy tập lái tại sân tập có mái che",
    title: "Thực hành xe máy",
    description: "Từng bước luyện tập để tự tin hơn khi điều khiển xe.",
  },
] as const;

export function AboutGallerySection({ showAboutLink = false }: { showAboutLink?: boolean }) {
  return (
    <section className="mx-auto w-[min(1180px,calc(100%-40px))] py-[64px] text-[#14284b] max-[680px]:w-[calc(100%-32px)] max-[680px]:py-[48px]" aria-labelledby="about-gallery-heading">
      <div className="mb-8 flex items-end justify-between gap-6 max-[680px]:flex-col max-[680px]:items-start">
        <div className="max-w-[650px]">
          <span className="font-sans text-xs font-extrabold tracking-[.12em] text-[#1d5fe0]">HÌNH ẢNH VỀ CHÚNG TÔI</span>
          <h2 id="about-gallery-heading" className="mt-2 font-display text-[clamp(30px,4vw,44px)] leading-[1.1] font-extrabold tracking-[-.035em]">Một góc hành trình học lái cùng thầy Ngô Trung Vĩnh Thọ.</h2>
          <p className="mt-3 font-sans text-sm leading-[1.7] font-semibold text-[#4f6285]">Cùng nhìn lại người hướng dẫn, xe tập lái và không gian thực hành qua những hình ảnh tại sân tập.</p>
        </div>
        {showAboutLink && <Link href="/ve-chung-toi" className="inline-flex shrink-0 items-center gap-2 rounded-[13px] border-2 border-[#14284b] bg-[#ffc93c] px-[14px] py-[10px] font-sans text-[13px] font-extrabold shadow-[3px_4px_0_#14284b] transition-colors hover:bg-[#ffe089]">Tìm hiểu về chúng tôi <span aria-hidden="true">↗</span></Link>}
      </div>
      <div className="grid grid-cols-3 gap-[22px] max-[900px]:grid-cols-2 max-[680px]:grid-cols-1">
        {photos.map((photo) => (
          <article key={photo.src} className="min-w-0 overflow-hidden rounded-[23px] border-[2.5px] border-[#14284b] bg-white shadow-[5px_6px_0_#14284b]">
            <div className="relative aspect-[4/3] overflow-hidden bg-[#e8f1fa]">
              <Image src={photo.src} alt={photo.alt} fill sizes="(max-width: 680px) 100vw, (max-width: 900px) 50vw, 33vw" className="object-cover" />
            </div>
            <div className="p-5">
              <h3 className="font-display text-xl leading-tight font-extrabold">{photo.title}</h3>
              <p className="mt-2 font-sans text-[13px] leading-[1.6] font-semibold text-[#4f6285]">{photo.description}</p>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
