# Serialization Lab (`GraphsSuse`)

A JavaFX desktop application for **CSIT228 — LA8** that demonstrates Java object serialization (`Serializable`, `ObjectOutputStream`, `ObjectInputStream`) through an interactive blueprint-themed ball/vertex board.

## Features

- **Add Balls**: Click **Add Ball** in the header to place a new 84 px circular node (default label `?`) at a random position inside the visible board viewport.
- **Drag to Move**: Click and drag any ball with the primary mouse button to reposition it within the board boundaries.
- **Click to Rename**: Left-click a ball to open the **Rename ball** dialog and edit its label.
- **Right-Click to Delete & Undo**: Right-click a ball and choose **Delete** to remove it. Deleted balls are tracked in an undo stack (`Undo Delete` restores the most recently deleted ball to its previous layer order).
- **Save & Load (`vertex.txt`)**: Click **Save** to serialize the current list of `Vertex` objects (`xPos`, `yPos`, `elem`) to `vertex.txt`. When the application launches, it automatically loads `vertex.txt` if present.
- **Blueprint Workspace UI**: Features a 24 px minor / 120 px major coordinate grid canvas, cursor radial glow overlay, live ball counter in the footer, and an empty-state prompt when no balls exist.

## Tech Stack

- **Java**: 19
- **JavaFX**: 19 (`javafx-controls`, `javafx-fxml`)
- **Build Tool**: Maven (`javafx-maven-plugin` 0.0.8, Maven Wrapper included)

## Project Structure

```text
LA8_Suse/
├── pom.xml
├── mvnw / mvnw.cmd
├── vertex.txt                                      # Serialized Vertex list (created/updated on Save)
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/example/graphssuse/
    │       ├── HelloApplication.java               # JavaFX entry point (900x700 window, min 640x420)
    │       ├── HelloController.java                # Board logic, grid rendering, drag/rename/delete/undo, serialization
    │       └── Vertex.java                         # Serializable model storing xPos, yPos, and elem
    └── resources/com/example/graphssuse/
        ├── hello-view.fxml                         # FXML layout for header, scrollable board, and footer
        └── blueprint.css                           # Dark blueprint stylesheet
```

## Running the Application

Ensure **JDK 19** (or compatible) is configured on your `PATH` / `JAVA_HOME`, then run with the Maven Wrapper:

**Windows (PowerShell / Command Prompt):**

```powershell
.\mvnw.cmd clean javafx:run
```

**macOS / Linux:**

```bash
./mvnw clean javafx:run
```

If you have Maven installed globally, you can also run:

```bash
mvn clean javafx:run
```

## Controls

| Action | Control |
| --- | --- |
| Add a new ball | Click **Add Ball** |
| Move a ball | Left-click + drag |
| Rename a ball | Left-click |
| Delete a ball | Right-click → **Delete** |
| Restore deleted ball | Click **Undo Delete** |
| Persist board state | Click **Save** (writes `vertex.txt`) |
