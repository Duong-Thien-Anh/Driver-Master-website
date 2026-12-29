export type Course = {
  id: string;
  code: string;
  title: string;
  category: string;
  vehicle: string;
  tuition: number;
  description: string;
  features: string[];
  accent: "blue" | "cyan" | "violet";
};

export const trainingLocation = "1772V đường Võ Nguyên Giáp, Phước Thắng, TP Vũng Tàu";
export const admissionsOffice = "LK10 Hàng Điều 1, Khu Khang Linh, Rạch Dừa, TP Vũng Tàu";

export const coursePresentation: Pick<Course, "code" | "category" | "vehicle" | "features" | "accent">[] = [
  {
    code: "A1", category: "Di chuyển hằng ngày",
    vehicle: "Mô tô hai bánh đến 125cm³ hoặc xe điện đến 11kW",
    features: ["Lý thuyết luật giao thông", "Kỹ năng điều khiển xe", "Thực hành sân tập"], accent: "cyan",
  },
  {
    code: "A", category: "Mô tô phân khối lớn",
    vehicle: "Mô tô hai bánh trên 125cm³ hoặc xe điện trên 11kW",
    features: ["Lý thuyết luật giao thông", "Kỹ thuật kiểm soát mô tô", "Thực hành sân tập"], accent: "violet",
  },
  {
    code: "B-STĐ", category: "Ô tô số tự động",
    vehicle: "Ô tô hạng B sử dụng hộp số tự động",
    features: ["Lý thuyết & mô phỏng", "Sa hình trên xe số tự động", "Thực hành đường trường & DAT"], accent: "blue",
  },
  {
    code: "B-CK", category: "Ô tô số sàn",
    vehicle: "Ô tô hạng B sử dụng hộp số cơ khí (số sàn)",
    features: ["Lý thuyết & mô phỏng", "Kỹ năng côn, số, ga", "Sa hình, đường trường & DAT"], accent: "blue",
  },
  {
    code: "C1", category: "Định hướng nghề nghiệp",
    vehicle: "Xe tải có khối lượng toàn bộ theo thiết kế trên 3,5 đến 7,5 tấn",
    features: ["Lý thuyết & mô phỏng", "Kỹ thuật vận hành xe tải", "Sa hình, đường trường & DAT"], accent: "violet",
  },
];

export function formatTuition(amount: number): string {
  return `${new Intl.NumberFormat("vi-VN").format(amount)}đ`;
}
