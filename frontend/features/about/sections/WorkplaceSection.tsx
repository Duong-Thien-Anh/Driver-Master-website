import Image from "next/image";

const photos = [
  {
    src: "/Introduct_1.jpg",
    alt: "Toàn cảnh dàn xe tập lái tại sân thực hành",
    label: "Đội xe tập lái",
    className: "md:col-span-2 md:row-span-2",
  },
  {
    src: "/Introduct_4.jpg",
    alt: "Học viên ngồi trong phòng học lý thuyết",
    label: "Không gian học lý thuyết",
    className: "md:col-span-2",
  },
  {
    src: "/Introduct_2.jpg",
    alt: "Xe tập lái xếp hàng tại điểm xuất phát trên sân tập",
    label: "Điểm xuất phát trên sân",
    className: "",
  },
  {
    src: "/Introduct_3.jpg",
    alt: "Xe tập lái đỗ dọc đường trong sân thực hành lúc chiều muộn",
    label: "Một góc sân thực hành",
    className: "",
  },
] as const;

export function WorkplaceSection() {
  return (
    <section aria-labelledby="workplace-heading" className="bg-[#cfe8ff] py-16 text-[#14284b] max-[680px]:py-12">
      <div className="mx-auto w-[min(1180px,calc(100%-40px))] max-[680px]:w-[calc(100%-32px)]">
        <div className="mb-8 max-w-[720px]">
          <span className="font-sans text-xs font-extrabold tracking-[.12em] text-[#1d5fe0]">KHÔNG GIAN HỌC TẬP & THỰC HÀNH</span>
          <h2 id="workplace-heading" className="mt-2 font-display text-[clamp(30px,4vw,44px)] leading-[1.1] font-extrabold tracking-[-.035em]">Nơi mỗi hành trình cầm lái bắt đầu.</h2>
          <p className="mt-3 font-sans text-sm leading-[1.7] font-semibold text-[#344664]">Cùng xem phòng học, đội xe và những góc sân tập qua hình ảnh thực tế.</p>
        </div>
        <div className="grid gap-4 md:grid-cols-4 md:grid-rows-2">
          {photos.map((photo, index) => (
            <figure key={photo.src} className={`group relative m-0 aspect-[4/3] min-h-[230px] overflow-hidden rounded-[22px] border-[2.5px] border-[#14284b] bg-white shadow-[4px_5px_0_#14284b] md:aspect-auto ${photo.className}`}>
              <Image src={photo.src} alt={photo.alt} fill sizes={index === 0 ? "(max-width: 768px) 100vw, 50vw" : index === 1 ? "(max-width: 768px) 100vw, 50vw" : "(max-width: 768px) 100vw, 25vw"} className="object-cover transition-transform duration-500 group-hover:scale-[1.03] motion-reduce:transition-none" />
              <figcaption className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-[#14284b]/85 to-transparent px-5 pt-12 pb-4 font-sans text-sm font-extrabold text-white">{photo.label}</figcaption>
            </figure>
          ))}
        </div>
      </div>
    </section>
  );
}
