ALTER TABLE recognition_task
    ALTER COLUMN ocr_vendor SET DEFAULT 'LLM_OCR';

UPDATE recognition_task
SET ocr_vendor = 'LLM_OCR'
WHERE ocr_vendor = 'BAIDU_OCR';
