UPDATE employee
SET password = '$2a$10$I1cTE/Myk6Okhk2C290j.eXAfXJu/7Nfal61v.FHrNbKUhqJQPytW'
WHERE (email IN('john@ecoreno.test', 'greg@ecoreno.test', 'matt@ecoreno.test'))