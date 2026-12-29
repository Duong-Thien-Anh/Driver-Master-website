import { AboutIntroSection } from "./sections/AboutIntroSection";
import { AboutInformationSection } from "./sections/AboutInformationSection";
import { AboutGallerySection } from "./sections/AboutGallerySection";

export function AboutPage() {
  return (
    <>
      <div className="mx-auto w-[min(1180px,calc(100%-40px))] pt-[54px] text-[#14284b] max-[680px]:w-[calc(100%-32px)] max-[680px]:pt-10">
        <AboutIntroSection />
      </div>
      <AboutGallerySection />
      <div className="mx-auto w-[min(1180px,calc(100%-40px))] pb-[72px] text-[#14284b] max-[680px]:w-[calc(100%-32px)] max-[680px]:pb-[54px]">
        <AboutInformationSection />
      </div>
    </>
  );
}
