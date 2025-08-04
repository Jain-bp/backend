-- 更新face_image_path字段类型以支持存储完整的base64图片数据
ALTER TABLE face_info MODIFY COLUMN face_image_path LONGTEXT COMMENT '人脸图片Base64数据'; 