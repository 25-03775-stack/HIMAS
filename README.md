# HIMAS – Heat Impact Management and Assistance System

**OOP 101 – Object-Oriented Programming · Group 9 · Section 2114 · 1st Semester, AY 2026–2027**

## 1. Project Title
HIMAS – Heat Impact Management and Assistance System

## 2. Project Description
HIMAS is a Java-based application that helps people in Batangas understand and prepare for health risks caused by extreme heat. A Java backend (built with Java's `HttpServer`) retrieves live weather data, computes the heat index, classifies the risk, and stores the user's risk profile. The user works with a web-based interface (HTML, CSS, JavaScript) opened in a browser on the same computer.

## 3. Problem Being Addressed
Extreme heat and high humidity can cause heat cramps, heat exhaustion, and heat stroke. Students, outdoor workers, commuters, and people with health conditions are especially vulnerable, yet many do not know how heat and humidity affect their health, which activities are safe, or where to find healthcare facilities and emergency contacts. HIMAS gathers this information in one application.

## 4. Project Objectives
**General objective:** To develop a Java-based application that helps individuals assess, understand, and manage potential health risks associated with extreme heat through heat index information, personalized activity advice, and accessible emergency assistance resources.

**Specific objectives:**
1. Retrieve the current temperature and humidity of a selected Batangas city/municipality, compute the heat index, and identify the PAGASA category and the risk classification (LOW, MODERATE, HIGH, CRITICAL).
2. Create a personalized risk profile (name, age, weight, risk factor).
3. Provide physical activity recommendations and safety reminders based on the risk profile.
4. Provide an emergency facility directory (name, type, address, contact number).
5. Allow users to add, view, and delete trusted emergency contacts with validation.
6. Apply Java programming concepts and OOP principles.
7. Provide an organized graphical interface with a home page and navigation.

## 5. Target Users
| Target user | How they use HIMAS |
|---|---|
| Students | Check heat conditions before school and outdoor activities |
| Outdoor workers | Check heat risk levels and safety advice before outdoor tasks |
| Commuters | Understand heat exposure during daily travel |
| Individuals with health risk factors | Use the risk profile to get activity advice |
| General public | Access heat information, facilities, and emergency contacts |

## 6. Main Features
1. **Heat Index Monitor** – select one of the 34 Batangas cities/municipalities; the backend gets live temperature, humidity, and apparent temperature from Open-Meteo, computes the heat index, and shows the PAGASA category, risk level, safety headline, and water guidance.
2. **Risk Profile** – enter name, age, weight, and risk factor; the profile is sent to the Java backend and saved in the browser session.
3. **Physical Activity Advice** – reads the profile from the backend and shows recommended activities and a safety reminder (specific advice for LOW, MODERATE, HIGH, CRITICAL; general advice for other risk factors).
4. **Emergency Facility Directory** – table of hospitals, health centers, and clinics with type, address, and tap-to-call number.
5. **Trusted Emergency Contacts** – add (name, relationship, phone), view, and delete contacts; validates required fields and phone format; saved in browser local storage.
6. **Home Page and Navigation** – main page with feature buttons, emergency shortcut icons, and a navigation bar on each page.

## 7. Technologies Used
- Java (JDK 11 or newer) – `com.sun.net.httpserver.HttpServer`, `java.net.http.HttpClient`, regular expressions
- HTML5, CSS3, JavaScript – user interface
- Open-Meteo Geocoding and Forecast API – live weather data (no API key needed)
- Visual Studio Code, Git and GitHub

## 8. Team Members and Roles
| No. | SR-Code | Name | Role | GitHub Username |
|---|---|---|---|---|
| 1 | 25-03775 | Mardo, Jenny Rose L. | Project Leader / Documentation and Testing Lead | 25-03775-stack |
| 2 | 25-06310 | Marasigan, Jairus Wilhelm D. | Lead Programmer | ynotwalnut-svg |
| 3 | 23-01701 | Chavez, Christian Gerald R. | System and Design Lead | zeiciann |

## 9. OOP Concepts Demonstrated
| Concept | Where it is used |
|---|---|
| Classes and objects | `Backend`, `HeatServer`, `HeatAssessmentService`, `HeatData`; nested `AssessHandler`, `ProcessNameHandler`, `ProfileHandler`, `Result`, `Weather` |
| Encapsulation | Private static profile fields in `Backend` accessed only through the handlers; private constructors in `HeatAssessmentService` and `HeatData`; private helper methods (`fetchWeather()`, `httpGet()`, `levelOf()`); final constants |
| Inheritance | `AssessHandler`, `ProcessNameHandler`, and `ProfileHandler` implement Java's `HttpHandler` interface |
| Polymorphism | `createContext()` accepts any `HttpHandler`; the server calls `handle()` and each handler's overridden version runs (dynamic method dispatch) |
| Abstraction | `HttpHandler` interface; `HeatAssessmentService.assess()` hides the weather API calls and heat index computation behind one method |
| Exception handling | try-catch in handlers returns JSON errors (HTTP 400); clear exception messages for missing locations and weather errors |
| Arrays / collections | `ACTIVITIES`, `PLACES`, `CROWDS`, `LEVEL_NAMES`, `LEVEL_COLORS`, `STATUS` (2-D array), `List<String>`, `HashMap` |

## 10. Instructions for Running the Program
1. Install Java JDK 11 or newer and check with `java -version`.
2. Open a terminal in `himasprot/BACKEND`.
3. Compile: `javac *.java`
4. Run the backend: `java Backend` (shows *HIMAS Unified Java Backend running at http://localhost:8080*). Keep this window open.
5. Open `himasprot/FRONTEND/main-page.html` in a browser.
6. An internet connection is needed for the Heat Index Monitor.
7. Stop the backend with `Ctrl + C`.

## 11. Sample Screenshots
Place screenshots in a `screenshots/` folder:

| Home | Risk Profile | Activity Advice |
|---|---|---|
| ![](screenshots/01-Home.png) | ![](screenshots/02-Risk-Profile.png) | ![](screenshots/03-Activity-Advice.png) |

| Emergency Facilities | Trusted Contacts | Heat Index |
|---|---|---|
| ![](screenshots/04-Emergency-Facilities.png) | ![](screenshots/05-Trusted-Contacts.png) | ![](screenshots/Heat-Index.png) |

## 12. Known Limitations
1. The interface runs in a browser with a local Java backend; it is not a mobile app.
2. The Heat Index Monitor needs internet and covers Batangas cities/municipalities only; no manual temperature/humidity input.
3. The risk profile is kept in backend memory and is cleared when the backend restarts.
4. Trusted contacts are stored only in the browser of that device.
5. The facility directory is a fixed list of sample facilities without search.
6. Results are for awareness only and do not replace medical advice or emergency services.

## 13. Future Improvements
- Manual temperature and humidity input and hourly forecasts
- Search and filter in the facility directory with verified facility data
- Edit function and backend storage for trusted contacts
- Saving the risk profile to a file or database
- Heat alerts and notifications; mobile version

## 14. Project Contributors
Group 9 – HIMAS Development Team: Chavez, Christian Gerald R.,  Marasigan, Jairus Wilhelm D. , Mardo, Jenny Rose L.
Weather data provided by [Open-Meteo](https://open-meteo.com). Heat index risk categories based on PAGASA.
