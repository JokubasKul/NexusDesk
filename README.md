# README

NexusDesk - yra JavaFX darbalaukio programa skirta projektų, užduočių ir užrašų tvarkymui, svarbių svetainių atsiminimui, matavimo vienetų konvertavimui.

Šia sistemą sukūrė Jokūbas Kulbokas

Sistemai yra reikalingi šie įrankiai:
* Java JDK        21
* JavaFx          21
* SQlite          3.46.1.0
* JUnit Jupiter   5.11.4
* Jacoco          0.8.12

Sistemą reikia paimti iš https://github.com/JokubasKul/NexusDesk

Sistemą reikią paleisti per InteliJ IDEA.  
Per InteliJ IDEA pom.xml failą galimą automatiškai parsisiųsti visas priklausomybes (Viršui dešiniame kampe).      
![img.png](readme_pictures/dependancy_installing.png)

Programą reikia paleisti pro - Maven - Plugins - javafx - javafx:run        
![img.png](readme_pictures/program_running.png)

Testams reikia paleisti pro - Maven - Lifecycle - clean ir verify    
![img.png](readme_pictures/tests_activation.png)

Testų rezultatai bus sugeneruoti per target/site/jacoco/index.html    
![img.png](readme_pictures/test_results_location.png)

Štai Github testo rezultatai:
![img.png](readme_pictures/github_results.png)
