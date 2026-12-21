ALTER TABLE students
    ADD COLUMN idClasse INT NULL,
    ADD CONSTRAINT fk_students_classe
        FOREIGN KEY (idClasse) REFERENCES Classe (idClasse)
        ON DELETE SET NULL;
