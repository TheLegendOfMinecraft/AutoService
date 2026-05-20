# 🔧 AutoService Manager

Aplicație JavaFX pentru evidența unui service auto: clienți, automobile și reparații.

---

## 📋 Cerințe de sistem

- **Java 17+** (JDK)
- **Maven 3.8+**

---

## 🚀 Cum se rulează

```bash
# 1. Intri în directorul proiectului
cd autoservice

# 2. Compilare și rulare
mvn javafx:run

# SAU — build jar și rulare manuală
mvn package
java --module-path <calea-spre-javafx-lib> --add-modules javafx.controls,javafx.fxml -jar target/autoservice-1.0-SNAPSHOT-jar-with-dependencies.jar
```

> **Nota:** La prima pornire se creează automat fișierul `autoservice.db` (SQLite) și se inserează date de test.

---

## 🗂 Structura proiectului

```
autoservice/
├── src/main/java/com/autoservice/
│   ├── MainApp.java                   # Punct de intrare
│   ├── model/
│   │   ├── BaseEntity.java            # Clasă abstractă (moștenire)
│   │   ├── Client.java                # Extinde BaseEntity
│   │   ├── Automobile.java            # Extinde BaseEntity
│   │   ├── Repair.java                # Extinde BaseEntity
│   │   ├── RepairStatus.java          # Enum
│   │   └── Exportable.java            # Interfață
│   ├── dao/
│   │   ├── DatabaseManager.java       # Singleton – conexiune SQLite
│   │   ├── ClientDao.java             # CRUD clienți
│   │   ├── AutomobileDao.java         # CRUD automobile
│   │   └── RepairDao.java             # CRUD + rapoarte
│   ├── controller/
│   │   ├── MainController.java        # Navigare între secțiuni
│   │   ├── ClientController.java
│   │   ├── AutomobileController.java
│   │   ├── RepairController.java
│   │   └── ReportController.java
│   └── util/
│       ├── Validator.java             # Validare date
│       └── ExportUtil.java            # Export .txt / .csv
├── src/main/resources/
│   ├── com/autoservice/view/          # Fișiere FXML
│   └── css/style.css                  # Stiluri
└── pom.xml
```

---

## 🧩 Elemente OOP implementate

| Element | Unde |
|---|---|
| **Clase** | `Client`, `Automobile`, `Repair`, `BaseEntity` |
| **Moștenire** | `Client`, `Automobile`, `Repair` extind `BaseEntity` |
| **Polimorfism** | metoda `getDisplayName()` suprascrisă în fiecare clasă |
| **Interfață** | `Exportable` — `toCsvRow()`, `toReportLine()` |
| **Enum** | `RepairStatus` — PENDING, IN_PROGRESS, COMPLETED, CANCELLED |
| **Colecții** | `List<Client>`, `List<Automobile>`, `List<Repair>` |

---

## 📊 Rapoarte disponibile

1. **Venituri per client** — suma reparațiilor finalizate per client (export .txt și .csv)
2. **Reparații active** — toate reparațiile PENDING sau IN_PROGRESS (export .txt)
3. **Statistici generale** — total, finalizate, în lucru, în așteptare, venituri (export .txt)

---

## 🛡️ Validări implementate

- Câmpuri obligatorii goale → mesaj de eroare
- Format email invalid → mesaj
- Telefon — doar cifre, 9-15 caractere
- An fabricație — între 1900 și anul curent
- Preț — nu poate fi negativ
- Erori BD, export → tratate cu `try-catch` și mesaj utilizator

---

## 🖥️ Funcționalități

- ✅ CRUD complet pentru Clienți, Automobile, Reparații
- ✅ Căutare în timp real (toate tabelele)
- ✅ Filtrare reparații după status
- ✅ 3 rapoarte cu export .txt / .csv
- ✅ Confirmare înainte de ștergere
- ✅ Date de test inserate automat la prima pornire
- ✅ Interfață grafică JavaFX cu navigare între secțiuni
