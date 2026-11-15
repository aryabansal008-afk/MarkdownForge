# MarkdownForge 

## About the Project

MarkdownForge is a simple Static Site Generator built using Java. It takes Markdown (`.md`) files from a folder, converts their content into HTML, and saves the generated pages in a separate `dist` folder.

The main purpose of this project is to demonstrate how Object-Oriented Programming concepts can be used to build a practical application. Instead of writing all the logic in one place, the program uses different classes to handle Markdown elements such as headings, paragraphs, and bold text.

The application also supports multiple Markdown files, including files inside subfolders.

## Features

- Converts Markdown files into HTML pages.
- Supports H1 and H2 headings using `#` and `##`.
- Converts normal text into paragraphs.
- Supports bold text using `**text**`.
- Adds a basic HTML layout and CSS styling to every page.
- Processes Markdown files from subfolders.
- Automatically creates a `dist` folder for generated HTML files.
- Handles invalid folder paths and file-related errors.

## Project Structure

```text
MarkdownForge_Final/
│
├── MarkdownForge.java
├── README.md
│
├── docs/
│   ├── index.md
│   └── guides/
│       └── getting-started.md
│
└── dist/
    ├── index.html
    └── guides/
        └── getting-started.html
```

- **MarkdownForge.java:** Contains the Java code for the application.
- **docs/:** Stores the Markdown files that need to be converted.
- **dist/:** Contains the generated HTML pages.
- **README.md:** Explains the project and how to use it.

## How to Run

You need Java installed on your computer. The project does not require any external libraries.

**Step 1: Open the project folder**

Extract the ZIP file and open the `MarkdownForge_Final` folder in your terminal or IDE.

**Step 2: Compile the Java program**

```bash
javac MarkdownForge.java
```

**Step 3: Run the program**

```bash
java MarkdownForge
```

**Step 4: Enter the source folder**

When the program asks for a source directory, enter:

```text
docs
```

The program will read the Markdown files from that folder and generate HTML files inside `dist`.

**Step 5: View the output**

Open `dist/index.html` in a web browser to see the generated page.

## Example

Suppose a Markdown file contains:

```markdown
# Welcome to MarkdownForge

This is a **simple** Java project.

## Features

It converts Markdown files into HTML.
```

The program converts this into:

```html
<h1>Welcome to MarkdownForge</h1>

<p>This is a <strong>simple</strong> Java project.</p>

<h2>Features</h2>

<p>It converts Markdown files into HTML.</p>
```

The HTML content is then placed inside a basic webpage layout with CSS styling.

## OOP Concepts Used

This project uses the main Object-Oriented Programming concepts covered in Java.

**1. Abstraction**

The `ElementParser` interface defines the methods that different Markdown parsers must implement.

**2. Inheritance**

Classes such as `HeadingParser` and `ParagraphParser` implement the common parser interface while providing their own functionality.

**3. Polymorphism**

The program selects the appropriate parser depending on the Markdown line being processed. Each parser has its own implementation of the rendering method.

**4. Encapsulation**

The `HTMLDocument` class keeps information such as the page title and generated content private and provides methods to manage that information.

Apart from OOP, the project also uses Java Collections, Streams, exception handling, `BufferedReader`, and `BufferedWriter`.

## How the Program Works

The working process is straightforward.

1. The user runs the Java program and enters the source folder path.
2. The program checks whether the folder exists and is valid.
3. It searches for Markdown files inside the folder and its subfolders.
4. Each Markdown file is read line by line.
5. The appropriate parser converts the Markdown content into HTML.
6. The generated content is added to a standard HTML structure with basic CSS.
7. Finally, the HTML files are saved inside the `dist` folder.

If a source file is inside a subfolder, the program maintains the same folder structure in the output.

## Conclusion

MarkdownForge is a small Java project that combines file handling, text processing, and Object-Oriented Programming.

Working on this project helped me understand how interfaces, classes, collections, and file streams can work together in a real application. It also demonstrates how dividing a program into smaller components makes the code easier to understand, maintain, and extend.

The current version supports basic Markdown formatting and can be extended in the future to handle links, lists, images and other Markdown elements.