flowchart TD
A[Start app] --> B[Kies rol]
B --> C[createUser kiest subclass]
C --> C1[HuisartsUser]
C --> C2[ApothekerUser]
C --> C3[FysioUser]
C --> C4[TandartsUser]

    C1 --> D[Administration krijgt User]
    C2 --> D
    C3 --> D
    C4 --> D

    D --> E[Open hoofdmenu]
    E --> F{Keuze?}

    F -->|0| G[Stop]
    F -->|1| H[Open patientmenu]

    H --> I[MenuPrinter krijgt Patient + User]
    I --> J[Toon opties via user.canX]
    J --> K{Gebruiker kiest functie}

    K -->|Bekijk medicatie| M[Administration gebruikt<br/>currentUser.canViewMedication]
    K -->|Consult schrijven| N[Administration gebruikt<br/>currentUser.canWriteConsult]
    K -->|Allergieën tonen| O[Administration gebruikt<br/>currentUser.canViewAllergies]

    M --> P[Concrete subclass bepaalt gedrag]
    N --> P
    O --> P

    P --> H