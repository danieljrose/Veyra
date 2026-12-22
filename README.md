# Veyra

**Real-time facial detection and tracking, built with Java and OpenCV.**

Veyra is a Java-based desktop application that uses computer vision to detect and track faces through a connected webcam. It processes video frames locally, identifies individual faces and maintains stable tracking as they move.

The project is built around OpenCV and Java 21, with a lightweight desktop interface.

## Features

- **Real-time face detection:** Detects multiple faces through a connected webcam.
- **Individual face tracking:** Assigns unique identifiers to detected faces and maintains them as they move.
- **Detection smoothing:** Reduces unnecessary movement and flickering in tracking boxes.
- **FPS monitoring:** Displays live processing performance.
- **Configurable detection:** Adjust detection strictness to balance sensitivity and accuracy.
- **Mirrored camera view:** Optional mirrored video display.
- **Local processing:** Camera frames are processed on the local machine and are not uploaded to an external service.
- **Resource management:** Handles camera connections, background processing and application shutdown.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core application |
| OpenCV 4.9 | Computer vision and face detection |
| Maven | Dependency and project management |
| Swing | Desktop graphical interface |
| JUnit 5 | Automated testing |

## Getting Started

### Requirements

- Java Development Kit (JDK) 21
- Apache Maven
- A connected webcam

OpenCV's native libraries are provided through the Maven dependency, so a separate OpenCV installation is not required.

### Installation

Clone the repository:

```bash
git clone https://github.com/YOUR-USERNAME/Vanta.git
```

Navigate into the project:

```bash
cd Vanta
```

Compile the application:

```bash
mvn clean compile
```

Launch Veyra:

```bash
mvn exec:java
```

Once the application opens, select **Start Camera** to begin face detection and tracking.

### Running Tests

Veyra includes automated tests for its detection, tracking, image conversion and camera-processing components.

Run the test suite with:

```bash
mvn test
```

The automated tests do not require a connected webcam.

## How It Works

Vanta uses a processing pipeline to transform raw webcam frames into tracked faces.

```text
Webcam
  |
  v
Frame Capture
  |
  v
Image Processing
  |
  v
Face Detection
  |
  v
Face Tracking & Smoothing
  |
  v
Visualisation
  |
  v
Desktop Interface
```

### Face Detection

OpenCV's Haar cascade classifier analyses grayscale video frames to identify potential faces.

### Face Tracking

Detected faces are matched against previously identified faces. Veyra uses bounding-box overlap and position matching to maintain individual tracking identifiers.

Tracking smoothing helps reduce jitter, while confirmation and persistence logic helps prevent temporary detection errors from disrupting the display.

### Visualisation

Detected faces are displayed with individual bounding boxes and identifiers. The interface also provides FPS monitoring and the current face count.

## Project Structure

```text
Vanta/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/facetracking/
    │   │   ├── app/
    │   │   ├── camera/
    │   │   ├── detection/
    │   │   ├── model/
    │   │   ├── ui/
    │   │   └── util/
    │   └── resources/
    │       └── classifiers/
    └── test/
        ├── java/
        └── resources/
```

## Future Development

Potential improvements include:

- More advanced face detection using OpenCV DNN models.
- Improved tracking under difficult lighting conditions.
- Additional visualisation options.
- Configurable camera and processing settings.
- Further performance optimisation.

## Privacy

Veyra is designed around local processing. Webcam frames are processed on the user's machine and are not transmitted to an external server by the application.

## Author

Developed independently as a Java and computer vision project.

---

*Vanta is an ongoing project. Features and functionality may change as development continues.*
