# Face Tracking

A small Java 21 desktop app that shows your webcam and draws a green box around
every face it sees. Everything runs locally: frames are processed on your computer
and are never saved, uploaded or sent anywhere.

## Features

- Live webcam view with a green box and a label ("Face 1", "Face 2", ...) on each face
- Handles several faces at once, each keeping its own number while it moves
- Smooth, steady boxes: no jitter, and no flicker when the detector briefly loses a face
- FPS and face count shown on the video
- **Mirror** checkbox (on by default, so it behaves like a mirror)
- **Strictness** slider: low finds more faces but more false alarms, high is pickier
- Clear status messages ("Camera running", "Could not open camera 0...", "Lost connection...")

## Requirements

- JDK 21
- Maven (the VS Code Maven extension is fine)
- A webcam

OpenCV's native libraries come bundled with the `org.openpnp:opencv` dependency, so
there is nothing else to install.

## Run

From the project root, in the VS Code terminal:

```powershell
mvn clean compile
mvn exec:java
```

Click **Start Camera**. The first time, Windows may ask whether apps can use the camera.

### Using a different camera

Camera `0` is the default. If you have several (or a virtual camera such as OBS),
pick another one with its index:

```powershell
mvn exec:java -Dcamera.index=1
```

## Test

```powershell
mvn test
```

The tests need no webcam. Detection is checked against a still photo
(`src/test/resources/images/sample_face.jpg`, NASA's public-domain portrait of
astronaut Eileen Collins), and the camera thread is checked with a fake camera.

## How it works

Each frame goes through the same pipeline on a background thread:

```text
webcam frame -> mirror -> detect faces -> track & smooth -> draw -> show
```

1. **Detect** (`FaceDetector`): OpenCV's Haar cascade classifier searches a
   greyscale copy of the frame. Wide frames are shrunk to 640px first for speed,
   and the boxes are scaled back up.
2. **Track** (`FaceTracker`): the detector has no memory, so on its own the boxes
   wobble and sometimes vanish for a frame. The tracker matches each detection to
   the face it saw before, moves the box only part of the way towards the new
   position (smoothing), waits for 3 sightings before showing a new face (hides
   one-frame false alarms), and keeps a face for up to 8 missed frames (hides flicker).
3. **Draw** (`FaceDrawer`): green boxes, labels and the FPS overlay.

## Project structure

```text
FaceTracking/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/facetracking/
    │   │   ├── app/        Main: starts everything and wires the buttons up
    │   │   ├── camera/     CameraManager (webcam), CameraService (background loop)
    │   │   ├── detection/  FaceDetector, FaceTracker, FaceDrawer, FrameProcessor,
    │   │   │               DetectionSettings, DetectionResult
    │   │   ├── model/      Face: a tracked face (id + box)
    │   │   ├── ui/         MainWindow, VideoPanel
    │   │   └── util/       OpenCvLoader, ImageConverter, FpsCounter, ResourceExtractor
    │   └── resources/classifiers/   haarcascade_frontalface_default.xml
    └── test/               unit tests + sample photo
```

## Troubleshooting

- **"Could not open camera 0"**: another app (Zoom, Teams, the Windows Camera app)
  may be using the webcam, or camera access is blocked in Windows Settings under
  Privacy & security > Camera. Close the other app, or try `-Dcamera.index=1`.
- **Boxes on things that aren't faces**: raise the Strictness slider.
- **Face not detected**: lower Strictness, face the camera, and make sure the room is
  lit from the front. This classifier is best with front-facing faces and struggles
  with sideways or tilted heads.
- **Low FPS**: close other camera apps and check that the machine isn't busy;
  detection speed depends mostly on your CPU.

## Ideas for next time

- Swap the Haar cascade for OpenCV's DNN face detector (YuNet), which handles
  angles, glasses and poor light much better
- Save a snapshot button
- Blur or pixelate faces instead of boxing them
