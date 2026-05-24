# ZorgApp

ZorgApp is een Java-consoleapplicatie voor het beheren van patiëntgegevens. In de app kunnen gebruikers patiëntinformatie bekijken, BMI berekenen, medicatie tonen, consulten beheren en allergieën inzien.

De applicatie werkt met verschillende rollen, zoals huisarts, fysiotherapeut, tandarts en apotheker. Elke rol heeft eigen rechten, waardoor niet iedere gebruiker dezelfde informatie kan bekijken of aanpassen.

## Doel

Dit project is gemaakt om te oefenen met objectgeoriënteerd programmeren in Java.  
De nadruk ligt op:

- classes en objecten
- inheritance
- polymorfisme
- encapsulation
- rollen en toegangsrechten
- duidelijke verdeling van verantwoordelijkheden

## Functionaliteiten

- Rol kiezen bij het starten van de app
- Patiëntgegevens bekijken
- BMI berekenen
- Patiëntenlijst tonen en patiënt selecteren
- Medicatie bekijken
- Medicatiedosering aanpassen
- Consulten bekijken en toevoegen
- Allergieën tonen

## Technieken

- Java
- Console-applicatie
- Objectgeoriënteerd programmeren
- Git en GitHub

## Status

Dit project is nog in ontwikkeling. De basisfunctionaliteiten werken en kunnen later worden uitgebreid met bijvoorbeeld opslag in een database, betere foutafhandeling of een grafische interface.

## Auteur

Gemaakt als oefenproject voor mijn ontwikkeling als software developer.

## Projectstructuur

De code is verdeeld in verschillende packages:

```text
## Projectstructuur


```text
src/
└── Zorgapp/
    ├── app/
    │   └── Zorgapp.java
    ├── menu/
    │   ├── Administration.java
    │   └── MenuPrinter.java
    └── model/
        ├── User.java
        ├── UserRole.java
        ├── Patient.java
        ├── PatientManager.java
        ├── Medication.java
        ├── MedicationList.java
        ├── Consult.java
        ├── ConsultList.java
        ├── HuisartsUser.java
        ├── FysioUser.java
        ├── TandartsUser.java
        └── ApothekerUser.java


De applicatie is opgebouwd uit drie onderdelen: `app` voor het startpunt, `menu` voor de menulogica en `model` voor de gebruikers, patiënten, medicatie en consulten.
