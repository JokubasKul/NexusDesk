# QUALITY STRATEGY

### **Įvadas**

NexusDesk - yra JavaFX darbalaukio programa skirta projektų, užduočių ir užrašų tvarkymui, svarbių svetainių atsiminimui, matavimo vienetų konvertavimui.

Šio dokumento paskirtis yra - aprašyti labiausiai rizikingas sistemos dalis. Ir kokie testai sudaro sistemą.


### Rizika remtas testavimas

#### Pirma rizika: Duomenų bazė

Sistemos duomenų bazė turi didžiausią riziką, joje yra laikomi visi duomenys. Jei duomenų bazės priėjimo metodai neteisingai veiks, tada gali duomenys būti neteisingi.

Duomenų bazės metodai ir modeliai yra testuojami su Unit testais.

Testuojama: 
*     Duomenų kūrimas, redagavimas ir pašalinimas
*     Išorinių raktų veikimas
*     Modelių veikimas

#### Antra rizika: Naudotojo sąsaja

Naudotojo sąsajoje yra prieinama duomenų bazė, kad duomenys galėtų būti išdėstomi naudotojui. Jeigu čia įvyks klaidos, naudotojai matys klaidingą informaciją.

Naudotojo sąsajos testavimui naudojami Integration testai.

Testuojama:
*     Ar duomenų bazės informacija yra teisingai pateikiama
*     Pridedami nauji duomenys
*     Redaguojami ęsami duomenys
*     Tikrinama ar tušti laukai yra teisingai apdorojami

### Testų piramidė

Sistemą sudaro du pagrindiniai testai: Unit ir Integration

Duomenų bazės metodai ir modeliai naudoja Unit testus, o naudotojo sąsaja kur yra pagrindinis funkcionalumas naudoja Integration testus, nes ten yra prieinama duomenų bazė

Testavimui yra naudojama JUnit 5
