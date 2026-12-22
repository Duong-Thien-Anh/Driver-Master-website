insert into courses(slug,name,license_class,tuition_fee,description,duration_text,published) values
('a1','Hạng A1 — Xe máy','A1',594000,'Học luật giao thông và kỹ năng điều khiển xe máy, rèn thói quen lái xe an toàn ngay từ đầu.','',true),
('a','Hạng A — Mô tô','A',2280000,'Làm quen với mô tô phân khối lớn, luyện khả năng giữ thăng bằng và kiểm soát xe trên sân tập.','',true),
('b-tu-dong','Hạng B — Số tự động','B-STĐ',18500000,'Từng bước làm chủ ô tô số tự động, từ thao tác cơ bản đến sa hình và thực hành đường trường.','',true),
('b-so-san','Hạng B — Số sàn','B-CK',18500000,'Rèn thao tác côn, số và ga; luyện sa hình và kỹ năng xử lý tình huống khi lái ô tô số sàn.','',true),
('c1','Hạng C1 — Xe tải','C1',21000000,'Luyện kỹ thuật vận hành xe tải, quan sát và xử lý tình huống trên sân tập và đường trường.','',true)
on conflict (slug) do nothing;

insert into class_sessions(course_id,start_date,location,capacity,status)
select id,current_date + 14,'Phường Phước Thắng, Vũng Tàu',20,'OPEN' from courses c
where c.slug='a1' and not exists (select 1 from class_sessions s where s.course_id=c.id);

insert into posts(slug,title,summary,content,published_at)
values ('lich-tu-van','Lịch tư vấn khóa học','Thông tin buổi tư vấn.','Liên hệ trung tâm để chọn lịch học phù hợp.',now())
on conflict (slug) do nothing;
