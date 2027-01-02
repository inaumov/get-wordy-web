INSERT INTO groups (id, group_name)
VALUES (4, 'super_admin');

INSERT INTO group_authorities (group_id, authority)
VALUES (4, 'P_MANAGE_CLASSES'),
       (4, 'P_MANAGE_THEMES'),
       (4, 'P_MANAGE_LEMMA');
