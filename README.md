# Gestational Diabetes Management App

An Android application designed to help pregnant women keep track of
important health information during gestational diabetes and make that
information easier to review with a doctor.

The app provides separate experiences for patients and doctors. Patients
can record health-related information and view their history, while
doctors can access patient details, review records, enter reports, and
manage related information.

## Features

### Patient Features

-   Patient registration and login
-   Patient profile and personal information
-   Blood glucose entry and history
-   Weight gain tracking and history
-   Fetal kick count tracking and history
-   Laboratory test information
-   Patient health history
-   Doctor reports
-   Medical therapy and related information
-   Exercise/resource videos
-   Reminder and notification settings

### Doctor Features

-   Doctor registration and login
-   Doctor profile
-   Search and view patient information
-   View patient blood glucose history
-   View weight gain history
-   View fetal kick count history
-   Enter laboratory test information
-   Add/view patient reports
-   View and manage therapy or drug-related information

## Tech Stack

### Android

-   Java
-   XML
-   Android Studio
-   Android SDK
-   AndroidX
-   Material Components
-   View Binding

### Networking

-   Retrofit
-   OkHttp
-   Volley
-   Gson

### Media

-   AndroidX Media/ExoPlayer for video playback

### Database

-   MySQL for server-side application data
-   PHP-based backend endpoints
-   SQLite for selected local application data

## How the Application Works

The application follows two main user flows:

``` text
                    Gestational Diabetes App
                             |
              +--------------+--------------+
              |                             |
           Patient                        Doctor
              |                             |
       Register / Login              Register / Login
              |                             |
          Patient Home                 Doctor Home
              |                             |
     +--------+---------+       +-------+--------+
     |        |         |       |       |        |
   Glucose  Weight   Fetal    Patient  History  Reports
   Tracking Tracking  Kicks   Details  Review   & Tests
     |        |         |       |       |        |
     +--------+---------+       +-------+--------+
              |                             |
              +---------- Health Data -------+
```

Patients enter their health information through the Android app. The
application communicates with PHP endpoints for server-side operations,
while selected information is also handled locally using SQLite.

## Main Modules

### Blood Glucose Tracking

Patients can enter blood glucose readings along with relevant details
and review their previous records. Doctors can view glucose history for
a patient.

### Weight Gain Tracking

The app allows patients to record weight-related information and view
their progress over time. Doctors can also review the available weight
history.

### Fetal Kick Count

Patients can record fetal movement/kick counts and review their history.
The doctor side provides access to the patient's recorded fetal kick
information.

### Patient and Doctor Management

The application includes separate registration, login, profile, and home
screens for patients and doctors.

### Reports and Laboratory Tests

Doctors can enter laboratory test information and create reports.
Patients can access their available reports through the application.

### Reminders and Notifications

The application includes reminder/notification functionality for
scheduled activities and user-configurable settings.

### Educational Resources

The project includes therapy/resource-related screens and video playback
functionality to provide supporting information to users.

## Project Structure

``` text
Gestational_Diabetes/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/example/gestational_diabetes/
│   │   │   │       ├── Patient*.java
│   │   │   │       ├── Doctor*.java
│   │   │   │       ├── BloodGlucose*.java
│   │   │   │       ├── FetalKick*.java
│   │   │   │       ├── WeightGain*.java
│   │   │   │       ├── LaboratoryTestActivity.java
│   │   │   │       ├── PatientReportActivity.java
│   │   │   │       ├── DoctorReportActivity.java
│   │   │   │       ├── SettingsActivity.java
│   │   │   │       └── APIService.java
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   ├── drawable/
│   │   │   │   ├── values/
│   │   │   │   └── xml/
│   │   │   └── AndroidManifest.xml
│   │   └── ...
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Requirements

Before running the project, make sure you have:

-   Android Studio
-   Android SDK with API level 35
-   JDK 17
-   An Android emulator or physical Android device
-   PHP
-   MySQL
-   A local web server such as XAMPP/WAMP for the PHP backend

The current Android project is configured with:

-   `compileSdk = 35`
-   `targetSdk = 35`
-   `minSdk = 26`
-   Java/JVM target 17

## Setup

### 1. Clone the project

``` bash
git clone <your-repository-url>
cd Gestational_Diabetes
```

### 2. Open in Android Studio

Open the project folder in Android Studio and allow Gradle to sync and
download the required dependencies.

### 3. Configure the PHP backend

The Android source code communicates with PHP endpoints for operations
such as:

-   Patient registration and login
-   Doctor registration and login
-   Blood glucose tracking
-   Weight gain tracking
-   Fetal kick tracking
-   Patient details
-   Laboratory tests
-   Reports
-   Drug/therapy information

The project currently contains endpoint references pointing to a local
network server. Before running the application on another machine,
update the server address in the Android source code to match your PHP
server.

> Do not commit private server addresses, database passwords, or other
> credentials to GitHub.

### 4. Configure MySQL

Create the required MySQL database and tables used by the PHP backend.

The Android project expects the PHP backend to provide the required
endpoints and database operations. The PHP backend/database scripts are
not included in this Android project repository, so they need to be
configured separately.

### 5. Run the application

1.  Start your PHP/MySQL server.
2.  Make sure the Android device/emulator can reach the backend server.
3.  Open the project in Android Studio.
4.  Select an emulator or connected device.
5.  Build and run the application.

## Important Backend Note

This repository contains the Android application code. It references a
separate PHP/MySQL backend through HTTP endpoints.

If you are sharing this project publicly on GitHub, replace any local IP
addresses in the source code with a configurable backend URL or a
placeholder before publishing.

## Libraries Used

Some of the major libraries configured in the project include:

-   AndroidX Core
-   AndroidX AppCompat
-   AndroidX Activity
-   AndroidX Lifecycle
-   Material Components
-   CardView
-   Retrofit
-   OkHttp
-   Gson
-   Volley
-   ExoPlayer

## Privacy and Security

This application handles health-related information, so a production
deployment should include appropriate security measures such as:

-   HTTPS instead of plain HTTP
-   Secure password storage
-   Proper authentication and authorization
-   Input validation
-   Secure API configuration
-   Protection of patient information
-   Removal of hard-coded server credentials and addresses

The current project is intended as an academic/development project and
should be reviewed and secured before being used with real patient data.

## Project Purpose

The goal of this project is to provide a simple digital platform for
recording and reviewing information related to gestational diabetes.
Instead of relying only on manually maintained records, users can enter
information through the application and access their history in one
place.

The project also demonstrates practical experience in Android
development, UI design, database connectivity, REST-style API
communication, local data storage, notifications, and role-based
patient/doctor workflows.

## Future Improvements

Some possible improvements for a production-ready version include:

-   Move all API URLs to a secure configuration
-   Add HTTPS and stronger authentication
-   Improve data validation and error handling
-   Add better visualizations for health history
-   Improve accessibility and UI consistency
-   Add automated testing
-   Separate backend and frontend repositories
-   Add secure cloud/server deployment
-   Improve patient data privacy and access control

## Disclaimer

This application is a software project for educational and development
purposes. It is not intended to replace professional medical advice,
diagnosis, or treatment. Any health-related decisions should be made
with guidance from a qualified healthcare professional.

## Author

**S. Sampath Kumar Reddy**

Computer Science and Engineering Graduate\
Interested in Software Engineering, Java, MySQL, and Full Stack
Development.
