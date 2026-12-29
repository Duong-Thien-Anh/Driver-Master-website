import type { Course } from "@/server/courses/course-service";
import { TuitionPreview } from "./components/TuitionPreview";
import { RegistrationForm } from "@/features/registration/RegistrationForm";
import { SiteFooter } from "./components/SiteFooter";
import { LogoIntroOverlay } from "@/shared/components/LogoIntroOverlay";
import { ScrollReveal } from "@/shared/components/ScrollReveal";
import { LandingHeroSection } from "./sections/LandingHeroSection";
import { SloganSection } from "./sections/SloganSection";
import { FeaturedCoursesSection } from "./sections/FeaturedCoursesSection";
import { FlyerSection } from "./sections/FlyerSection";
import { AboutGallerySection } from "@/features/about/sections/AboutGallerySection";
import { WorkplaceSection } from "@/features/about/sections/WorkplaceSection";

export function LandingPage({ courses }: { courses: Course[] }) {
  return (
    <>
      <LogoIntroOverlay />
      <main>
        <LandingHeroSection />
        <SloganSection />
        <FeaturedCoursesSection courses={courses} />
        <ScrollReveal>
          <AboutGallerySection showAboutLink featureTeacher />
        </ScrollReveal>
        <WorkplaceSection />
        <ScrollReveal>
          <TuitionPreview />
        </ScrollReveal>
        <ScrollReveal delay={80}>
          <RegistrationForm courses={courses} />
        </ScrollReveal>
        <FlyerSection />
        <ScrollReveal delay={80}>
          <SiteFooter />
        </ScrollReveal>
      </main>
    </>
  );
}
