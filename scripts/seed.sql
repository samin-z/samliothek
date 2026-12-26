-- Local demo data for Samliothek. Safe to re-run: existing seed IDs and unique keys are left alone.
-- Does not run on app start — apply with ./scripts/seed.sh after Flyway has migrated.

-- Books
INSERT INTO books (id, isbn, title, author, published_year)
SELECT '11111111-1111-1111-1111-111111111101', '9780132350884', 'Clean Code', 'Robert C. Martin', 2008
WHERE NOT EXISTS (SELECT 1 FROM books WHERE id = '11111111-1111-1111-1111-111111111101' OR isbn = '9780132350884');

INSERT INTO books (id, isbn, title, author, published_year)
SELECT '11111111-1111-1111-1111-111111111102', '9780201616224', 'The Pragmatic Programmer', 'Andrew Hunt', 1999
WHERE NOT EXISTS (SELECT 1 FROM books WHERE id = '11111111-1111-1111-1111-111111111102' OR isbn = '9780201616224');

INSERT INTO books (id, isbn, title, author, published_year)
SELECT '11111111-1111-1111-1111-111111111103', '9780201633610', 'Design Patterns', 'Erich Gamma', 1994
WHERE NOT EXISTS (SELECT 1 FROM books WHERE id = '11111111-1111-1111-1111-111111111103' OR isbn = '9780201633610');

-- Copies. book_id is resolved by ISBN so a pre-existing catalog row still gets copies if the barcode is free.
INSERT INTO copies (id, book_id, barcode, status)
SELECT '22222222-2222-2222-2222-222222222201', b.id, 'BIB-000001', 'AVAILABLE'
FROM books b
WHERE b.isbn = '9780132350884'
  AND NOT EXISTS (SELECT 1 FROM copies WHERE id = '22222222-2222-2222-2222-222222222201' OR barcode = 'BIB-000001');

INSERT INTO copies (id, book_id, barcode, status)
SELECT '22222222-2222-2222-2222-222222222202', b.id, 'BIB-000002', 'AVAILABLE'
FROM books b
WHERE b.isbn = '9780132350884'
  AND NOT EXISTS (SELECT 1 FROM copies WHERE id = '22222222-2222-2222-2222-222222222202' OR barcode = 'BIB-000002');

INSERT INTO copies (id, book_id, barcode, status)
SELECT '22222222-2222-2222-2222-222222222203', b.id, 'BIB-000003', 'AVAILABLE'
FROM books b
WHERE b.isbn = '9780201616224'
  AND NOT EXISTS (SELECT 1 FROM copies WHERE id = '22222222-2222-2222-2222-222222222203' OR barcode = 'BIB-000003');

INSERT INTO copies (id, book_id, barcode, status)
SELECT '22222222-2222-2222-2222-222222222204', b.id, 'BIB-000004', 'ON_LOAN'
FROM books b
WHERE b.isbn = '9780201633610'
  AND NOT EXISTS (SELECT 1 FROM copies WHERE id = '22222222-2222-2222-2222-222222222204' OR barcode = 'BIB-000004');

-- Members (example.com — not real inboxes)
INSERT INTO members (id, name, email, tier, joined_on)
SELECT '33333333-3333-3333-3333-333333333301', 'Sam', 'sam@example.com', 'STANDARD', '2026-01-10'
WHERE NOT EXISTS (SELECT 1 FROM members WHERE id = '33333333-3333-3333-3333-333333333301' OR email = 'sam@example.com');

INSERT INTO members (id, name, email, tier, joined_on)
SELECT '33333333-3333-3333-3333-333333333302', 'Alex', 'alex@example.com', 'PREMIUM', '2026-01-12'
WHERE NOT EXISTS (SELECT 1 FROM members WHERE id = '33333333-3333-3333-3333-333333333302' OR email = 'alex@example.com');

-- Loans attach to whoever already owns sam@example.com, so an earlier registration still demos history/return.
INSERT INTO loans (id, copy_id, member_id, checked_out_at, due_on, returned_at)
SELECT
    '44444444-4444-4444-4444-444444444401',
    c.id,
    m.id,
    '2026-01-01T10:00:00Z',
    '2026-01-15',
    '2026-01-20T12:00:00Z'
FROM members m
JOIN copies c ON c.barcode = 'BIB-000003'
WHERE m.email = 'sam@example.com'
  AND NOT EXISTS (SELECT 1 FROM loans WHERE id = '44444444-4444-4444-4444-444444444401');

INSERT INTO loans (id, copy_id, member_id, checked_out_at, due_on, returned_at)
SELECT
    '44444444-4444-4444-4444-444444444402',
    c.id,
    m.id,
    '2026-02-01T10:00:00Z',
    '2026-02-15',
    NULL
FROM members m
JOIN copies c ON c.barcode = 'BIB-000004'
WHERE m.email = 'sam@example.com'
  AND NOT EXISTS (SELECT 1 FROM loans WHERE id = '44444444-4444-4444-4444-444444444402')
  AND NOT EXISTS (SELECT 1 FROM loans WHERE copy_id = c.id AND returned_at IS NULL);

UPDATE copies
SET status = 'ON_LOAN'
WHERE barcode = 'BIB-000004'
  AND EXISTS (
      SELECT 1 FROM loans
      WHERE id = '44444444-4444-4444-4444-444444444402'
        AND returned_at IS NULL
  );

UPDATE copies
SET status = 'AVAILABLE'
WHERE barcode = 'BIB-000004'
  AND NOT EXISTS (
      SELECT 1 FROM loans
      WHERE copy_id = copies.id
        AND returned_at IS NULL
  );
