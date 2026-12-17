USE ZADANIE
GO

CREATE TABLE Phones
(ID INT PRIMARY KEY,
Brand varchar(30),
Price DECIMAL(8,2) NOT NULL CHECK(Price >=0),
Quantity INT NOT NULL CHECK (Quantity >0)
);
go





