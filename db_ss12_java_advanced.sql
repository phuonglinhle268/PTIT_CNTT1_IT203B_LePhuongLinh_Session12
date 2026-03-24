create database bt_javaAdvanced_ss12;
use bt_javaAdvanced_ss12;

create table Doctors (
    id int auto_increment primary key,
    code varchar(20) unique not null,
    full_name varchar(100) not null,
    pass varchar(255),          
    department varchar(100),
    created_at timestamp default current_timestamp
);

-- Thêm dữ liệu test
insert into Doctors (code, full_name, pass, department) values
('BS001', 'Nguyễn Văn A', 'matkhau123', 'Nội khoa'),
('BS002', 'Trần Thị B', 'abc@456', 'Ngoại khoa');

create table Vitals (
    vital_id int auto_increment primary key,
    patient_id int not null,
    temperature double,          -- Nhiệt độ (đơn vị °C)
    heart_rate int,              -- Nhịp tim (lần/phút)
    blood_pressure varchar(20),  -- Ví dụ: "120/80"
    recorded_at timestamp default current_timestamp
);

create table surgeries (
    surgery_id int primary key,
    base_cost decimal(15,2),
    insurance_id int
);

create table insurances (
    insurance_id int primary key,
    discount_percent decimal(5,2)
);

-- Chèn dữ liệu test
insert into insurances (insurance_id, discount_percent) values (1, 20.00);
insert into surgeries (surgery_id, base_cost, insurance_id) values (505, 10000000.00, 1);

delimiter //
create procedure GET_SURGERY_FEE(
    in surgery_id int,
    out total_cost decimal(15,2)
)
begin
    -- Logic tính toán ví dụ (bạn có thể thay đổi theo yêu cầu thực tế)
    -- Giả sử lấy từ bảng surgeries hoặc tính dựa trên loại phẫu thuật + bảo hiểm
    select
        COALESCE(s.base_cost + (s.base_cost * 0.1), 0)  -- ví dụ: chi phí cơ bản + 10% phí khác
        - COALESCE(i.discount_percent / 100 * s.base_cost, 0)  -- trừ giảm giá bảo hiểm nếu có
    into total_cost from surgeries s
    left join insurances i on s.insurance_id = i.insurance_id
    where s.surgery_id = surgery_id;
    
    -- Nếu không tìm thấy → trả về 0 hoặc NULL
    if total_cost is null then
        set total_cost = 0.00;
    end if;
end //
delimiter ;

CREATE TABLE Results (
    id int auto_increment primary key,
    data text not null,
    inserted_at timestamp default current_timestamp
);