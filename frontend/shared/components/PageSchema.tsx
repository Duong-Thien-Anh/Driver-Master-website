import { trainingLocation, type Course } from "@/features/courses/data/course-catalog";
import { instructor, origin, pages, phone, type PagePath } from "@/shared/seo";

const teacher = { "@type": "Person", "@id": `${origin}/#teacher`, name: instructor };

export function PageSchema({ path, courses = [] }: { path: PagePath; courses?: Course[] }) {
  const url = new URL(path, origin).href;
  const graph: Record<string, unknown>[] = [];
  if (path === "/") {
    graph.push(
      { "@type": "WebSite", url, name: "Thọ Ngô Đào Tạo Lái Xe", inLanguage: "vi", publisher: teacher },
      {
        "@type": "Service",
        name: pages[path].title,
        serviceType: "Đào tạo lái xe ô tô và mô tô",
        url,
        areaServed: trainingLocation,
        provider: {
          ...teacher,
          jobTitle: "Giáo viên dạy lái xe",
          image: `${origin}/About_Us_1.jpg`,
          telephone: phone || undefined,
        },
      },
    );
  } else {
    graph.push({
      "@type": "BreadcrumbList",
      itemListElement: [
        { "@type": "ListItem", position: 1, name: pages["/"].name, item: `${origin}/` },
        { "@type": "ListItem", position: 2, name: pages[path].name, item: url },
      ],
    });
  }
  for (const course of courses) {
    graph.push({
      "@type": "Course",
      name: course.title,
      description: course.description,
      provider: teacher,
      inLanguage: "vi",
    });
  }

  const data = { "@context": "https://schema.org", "@graph": graph };
  return <script type="application/ld+json" dangerouslySetInnerHTML={{ __html: JSON.stringify(data).replace(/</g, "\\u003c") }} />;
}
