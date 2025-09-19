# 🎬 Cinema - Spring Boot Application

Un progetto di gestione **cinema multisala** sviluppato con **Spring Boot** e **Java 17**.  
L’applicazione espone API REST per la gestione di film, sale e prenotazioni, utilizzando un database relazionale (MySQL).

---

## 🚀 Tecnologie utilizzate
- [Spring Boot 3.4.5](https://spring.io/projects/spring-boot)  
- Java 17  
- Spring Web (REST API)  
- Spring Data JPA  
- MySQL + MySQL Connector  
- Lombok  
- ModelMapper  
- JUnit & Spring Boot Starter Test  

---

## ⚙️ Configurazione

Creare un database MySQL, ad esempio chiamato `cinema`.  
Configurare le credenziali nel file `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cinema
spring.datasource.username=tuo_user
spring.datasource.password=tuo_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
