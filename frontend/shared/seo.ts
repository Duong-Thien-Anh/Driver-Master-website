import type { Metadata } from "next";
import { admissionsOffice, trainingLocation } from "@/features/courses/data/course-catalog";

export const origin = new URL(process.env.SITE_URL || "http://localhost:3000").origin;
export const instructor = "Ngô Trung Vĩnh Thọ";
export const employer = "Trung tâm Đào tạo và Sát hạch lái xe tỉnh Bà Rịa – Vũng Tàu  là đơn vị trực thuộc Công ty Cổ phần Đạt Phúc";
export const phone = process.env.NEXT_PUBLIC_CONTACT_PHONE?.trim();

export const pages = {
  "/": {
    name: "Trang chủ",
    title: "Học lái xe tại Vũng Tàu cùng thầy Ngô Trung Vĩnh Thọ",
    description: `Học lái xe máy và ô tô tại ${trainingLocation} cùng thầy ${instructor}. Xem các hạng A1, A, B, C1 và đăng ký tư vấn lịch học.`,
  },
  "/khoa-hoc": {
    name: "Khóa học",
    title: "Khóa học lái xe A1, A, B và C1 tại Vũng Tàu",
    description: `So sánh các khóa học xe máy, ô tô số tự động, số sàn và xe tải tại ${trainingLocation}. Xem nội dung thực hành và học phí từng khóa.`,
  },
  "/hoc-phi": {
    name: "Học phí",
    title: "Học phí lái xe A1, A, B và C1 tại Vũng Tàu",
    description: `Xem học phí lái xe và lịch khai giảng. Đăng ký trực tiếp tại văn phòng tuyển sinh ở ${admissionsOffice}.`,
  },
  "/lo-trinh": {
    name: "Lộ trình học",
    title: "Lộ trình học lái xe tại Vũng Tàu",
    description: "Tìm hiểu các bước học lái xe tại Vũng Tàu, từ học lý thuyết đến thực hành trên sân tập và chuẩn bị sát hạch.",
  },
  "/ve-chung-toi": {
    name: "Về chúng tôi",
    title: `Thầy ${instructor} | Dạy lái xe tại Vũng Tàu`,
    description: `Thầy ${instructor} hiện công tác tại ${employer}. Xem hình ảnh xe tập lái và sân thực hành tại ${trainingLocation}.`,
  },
};

export type PagePath = keyof typeof pages;

export function pageMetadata(path: PagePath): Metadata {
  const { title, description } = pages[path];
  const url = new URL(path, origin);
  const images = [{
    url: new URL("/About_Us_2.jpg", origin),
    alt: "Xe tập lái tại sân tập ở Vũng Tàu",
  }];
  return {
    title,
    description,
    alternates: { canonical: url },
    openGraph: { type: "website", locale: "vi_VN", siteName: "Thọ Ngô Đào Tạo Lái Xe", url, title, description, images },
    twitter: { card: "summary_large_image", title, description, images },
  };
}
