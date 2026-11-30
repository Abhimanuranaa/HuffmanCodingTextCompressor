# HUFFMAN CODING TEXT COMPRESSOR (HCTC)
**Compress Text. Save Space. Preserve Data.**

A BTech CSE project: a premium dark-navy/purple glassmorphism web app whose compression engine is
**real Huffman coding written in core Java**. HTML5 + CSS3 + JavaScript talk to the Java backend with `fetch()`.
No external libraries, no Maven, no Tomcat: only the JDK.

---------------------------------------------------------------------------------------------------

## 1. Project structure
```
HuffmanCodingTextCompressor/
├── frontend/                      (HTML, CSS, JS only)
│   ├── index.html                 Home / landing page
│   ├── dashboard.html             Dashboard (stats + SVG charts + recent history)
│   ├── compressor.html            Text Compressor (main feature)
│   ├── decompressor.html          Text Decompressor
│   ├── visualizer.html            Huffman Tree Visualizer
│   ├── history.html               Compression History (search, filter, CSV export, clear)
│   ├── about.html                 About Huffman coding
│   ├── css/style.css              Whole design system (glassmorphism, responsive)
│   └── js/script.js               Shared shell, API calls, charts, tree drawing
├── backend/
│   └── src/                       (Java only)
│       ├── Main.java  HuffmanNode.java  LeafNode.java  InternalNode.java  HuffmanTree.java
│       ├── HuffmanEncoder.java  HuffmanDecoder.java  EncodedData.java  FileFormat.java
│       ├── Compressor.java  TextCompressor.java  TextDecompressor.java
│       ├── CompressionResult.java  DecompressionResult.java
│       ├── CompressionRecord.java  CompressionHistory.java  CompressionTask.java
│       ├── JsonUtil.java  StringDemo.java  HuffmanSelfTest.java
│       └── exceptions/  InvalidTextException.java  CompressionException.java
├── .vscode/                       settings.json + launch.json (Run buttons)
├── run.bat / run.sh               One-click compile and run
└── README.md
```

## 2. How to run in VS Code (step by step)
1. **Install a JDK (version 11 or newer, 17 or 21 recommended)** from https://adoptium.net . Check with `java -version` and `javac -version` in a terminal. Both must work.
2. **Install VS Code** and the extension **"Extension Pack for Java"** (Microsoft).
3. Unzip the project. In VS Code choose **File > Open Folder** and open the **HuffmanCodingTextCompressor** folder (the one that contains `frontend` and `backend`).
4. Wait for the Java extension to finish loading (bottom-right status bar). `.vscode/settings.json` already tells it that `backend/src` is the source folder.
5. Start the server, using **either**:
   - Open `backend/src/Main.java` and click **Run** above `public static void main`, **or**
   - Press **F5** and pick **Run HCTC Server**, **or**
   - Open the VS Code terminal (**Ctrl + `**) and run `run.bat` (Windows) or `./run.sh` (Mac/Linux).
6. The console prints `Open: http://localhost:8080`. Open that address in Chrome/Edge/Firefox.
7. Try it: **Text Compressor** > paste text > **Compress Text** > **Download compressed file**. Then **Text Decompressor** > upload the `.hctc` file > **Decompress** > **Download .txt**.
8. Stop the server with **Ctrl + C** in the terminal (or the red square in the debug toolbar).

Other port: `java -cp backend/out Main 9090`. Do **not** open the HTML files by double-clicking: they must be opened through the Java server, because the pages call the backend API.

Run the automatic tests (optional): press F5 > **Run Self-Test**, or `java -cp backend/out HuffmanSelfTest`.

**Manual compile (any OS):**
```
javac -encoding UTF-8 -d backend/out backend/src/*.java backend/src/exceptions/*.java
java -cp backend/out Main
```

**Troubleshooting**
| Problem | Fix |
|---|---|
| `javac is not recognized` | Install a JDK (not only a JRE) and reopen the terminal. |
| `Address already in use` | Another program uses port 8080. Run `java -cp backend/out Main 9090`. |
| Page says "Backend offline" | The server is not running, or you opened the file directly instead of http://localhost:8080. |
| Could not find the 'frontend' folder | Run from the project root (the folder containing `frontend`). |

## 3. About the backend: why no Servlets?
The brief allows Servlets "if using a Servlet-based setup". Servlets need Tomcat/Jetty plus Maven, which makes the project hard to run. Instead the backend uses `com.sun.net.httpserver.HttpServer`, which is **built into the JDK**. It plays exactly the role of a servlet container: each `/api/...` URL is mapped to a handler method (like `doPost()` in a servlet) that reads the request and writes a response. Viva answer: *"Same idea as servlets (request in, response out); we used the JDK's own server so nothing else has to be installed."*

## 4. Purpose of every Java class
| Class | Purpose |
|---|---|
| `Main` | Entry point. Starts the HTTP server, serves the frontend files, maps API URLs to handlers, starts one worker `Thread` per compress/decompress request. |
| `HuffmanNode` | **Abstract** parent of all tree nodes. Holds frequency, implements `Comparable` so a PriorityQueue can order nodes. |
| `LeafNode` | Child of `HuffmanNode`. Stores one real character. |
| `InternalNode` | Child of `HuffmanNode`. Has a left child (0) and right child (1); frequency = sum of children. |
| `HuffmanTree` | Builds the tree with a `PriorityQueue`, generates the binary codes (`TreeMap`), counts nodes (BFS with a `Queue`), exports the tree as JSON. |
| `HuffmanEncoder` | Counts frequencies (`HashMap`) and converts text into packed bits/bytes. |
| `HuffmanDecoder` | Walks the tree bit by bit (0 left, 1 right) to turn bits back into text. |
| `EncodedData` | Small holder: packed bytes, padding bits, bit count, bit preview. |
| `FileFormat` | Defines the `.hctc` file layout (magic number, version, varint helpers). |
| `Compressor` | **Interface**: contract with `compress()` and a `default` method. |
| `TextCompressor` | Implements `Compressor`. Runs the whole compression pipeline, validates input, writes the `.hctc` file with metadata, builds statistics. |
| `TextDecompressor` | Reads and validates a `.hctc` file, rebuilds the same tree from the stored frequencies, decodes. |
| `CompressionResult` / `DecompressionResult` | Data classes (encapsulation) returned to the web layer. |
| `CompressionRecord` | One history row (operation, sizes, percentage, time, status). |
| `CompressionHistory` | **Shared** history (`ArrayList`) protected with `synchronized`; singleton; also dashboard statistics. |
| `CompressionTask` | `Runnable` executed on a worker thread; does the job and records history. |
| `JsonUtil` | Tiny JSON writer (static helpers + static nested class). |
| `StringDemo` | Console demo of String pool, immutability, StringBuilder vs StringBuffer. |
| `HuffmanSelfTest` | Console tests: round trips, Unicode, errors, concurrent history. |
| `InvalidTextException` | **Checked** custom exception for bad user input. |
| `CompressionException` | **Unchecked** custom exception for corrupt files / algorithm problems. |

## 5. Where each syllabus concept is used
**OOP**
- Classes/objects, constructors, `this`: `LeafNode`, `CompressionRecord`, `HuffmanTree`.
- Constructor chaining `this(...)` and overloading: `LeafNode(char,int)`, `CompressionRecord(...)`, `CompressionTask(String,..)` / `CompressionTask(byte[],..)`.
- Static members: `FileFormat.MAGIC`, `HuffmanEncoder.countFrequencies`, `TextCompressor.formatSize`, `CompressionHistory.getInstance()`, `JsonUtil`.
- Inheritance + abstraction + overriding + polymorphism: `HuffmanNode` (abstract) > `LeafNode`, `InternalNode` overriding `isLeaf()` / `describe()`; the tree code calls `node.isLeaf()` and the right version runs.
- Method overloading: `HuffmanEncoder.encode(text, tree)` / `encode(text, codesMap)`; `TextCompressor.compress(text)` / `compress(text, name)`.
- Interface: `Compressor` implemented by `TextCompressor` (`Compressor c = new TextCompressor();`).

**Arrays and Strings**
- Multidimensional array: `String[][] table` in `TextCompressor.buildTable` (rows = characters, columns = details).
- Immutability: `prefix + "0"` in `HuffmanTree.generateCodes` creates new Strings; demo in `StringDemo`.
- String pool: `StringDemo` (`==` vs `equals` vs `intern()`).
- `StringBuilder`: building bit strings and JSON. `StringBuffer`: shared activity log in `CompressionHistory` (thread-safe).
- Wrapper classes: `Map<Integer,Integer>`, autoboxing/unboxing in `countFrequencies`, `Integer.compareTo`.

**Exception handling**
- `try / catch / finally`: `CompressionTask.run()`.
- Multi-catch: `catch (InvalidTextException | CompressionException e)` in `CompressionTask` and `Main`.
- `throw` / `throws`: `TextCompressor.validate` throws the checked exception; `compress` declares `throws InvalidTextException`.
- Custom exceptions: `InvalidTextException` (checked), `CompressionException` (unchecked).
- Propagation: `HuffmanDecoder` > `TextDecompressor` > `CompressionTask` > `Main.sendError` > HTTP status + JSON error.
- try-with-resources: file streams in `TextCompressor` / `TextDecompressor`.
- Input validation: empty text, size limit, wrong magic number, invalid frequency table, truncated data.

**Collections**
- `HashMap` character frequencies. `TreeMap` sorted codes and sorted metadata. `LinkedHashMap` ordered stats/JSON.
- `PriorityQueue` Huffman tree construction (`HuffmanTree.buildTree`).
- `Comparable` (`HuffmanNode.compareTo`) and `Comparator` (frequency table sorting in `TextCompressor`).
- `ArrayList` history. `LinkedList` / `Queue` BFS in `nodeStats()`, newest-first history list.
- `HashSet` unique characters, `LinkedHashSet` first-appearance order, `TreeSet` sorted unique characters.
- `Iterator` (table building), `ListIterator` (walking history backwards), `Collections` (`sort`, `unmodifiableMap`).

**Multithreading**
- `Runnable`: `CompressionTask`; `Thread` created in `Main.runInWorker`.
- `start()` / `run()` / `join()` / `interrupt()`, `sleep()` (in `CompressionTask.run`), thread states `NEW > RUNNABLE > TIMED_WAITING > TERMINATED` (printed in the console).
- Daemon thread and priority: `worker.setDaemon(true)`, `setPriority(...)`.
- `synchronized` method / block, race condition and critical section: `CompressionHistory.addRecord` and `nextId()`; `Main.nextWorkerNumber()` (static synchronized).
- `volatile` status field. The HTTP server also uses a fixed thread pool so several requests run at once.

## 6. The algorithm in 6 lines
1. Count characters (`HashMap`).  2. One `LeafNode` per character into a `PriorityQueue`.
3. Repeat: remove the two smallest nodes, join under an `InternalNode` (frequency = sum).
4. Last node = root.  5. Left edge = `0`, right edge = `1`; path to a leaf = its code.
6. Replace each character by its code and pack the bits into bytes.

Example `abracadabra`: a=0, r=10, b=110, c=1110, d=1111 gives 23 bits instead of 88.
Ties in frequency are broken by the smaller character, so the tree is always identical and the decompressor can rebuild it.

## 7. The `.hctc` file format (metadata stored with the data)
```
"HCTC" magic (4 bytes) | version (1) | totalChars (varint) | distinct N (varint)
N x [ codePoint (varint) , frequency (varint) ]      <- Huffman metadata
padBits (1 byte)  | encoded data bytes ...
```
Characters are stored as Unicode code points, so emoji, Hindi, Chinese and special characters restore exactly.
Edge cases: empty text is rejected; a text with one distinct character gets the code `0`.
Honest note: for very short texts the header is bigger than the saving, so the compressed file can be larger. The UI shows this clearly; longer text compresses well (English text typically saves 35-45%).

## 8. API (what script.js calls)
| Method + URL | Body | Result |
|---|---|---|
| `POST /api/compress` | text (UTF-8), header `X-File-Name` | statistics, frequency/code table, bits, tree, `.hctc` file (base64) |
| `POST /api/decompress` | `.hctc` bytes | restored text + statistics |
| `POST /api/visualize` | text | tree + codes (not saved in history) |
| `GET /api/history`, `GET /api/stats` | - | history rows / dashboard totals |
| `POST /api/history/clear` | - | clears history |
| `GET /api/health` | - | server status (the green/red pill) |

## 9. Possible viva questions
- **Why PriorityQueue?** It always gives the lowest-frequency node in O(log n).
- **Why is Huffman lossless?** The code is prefix-free and the original frequencies are stored, so decoding is unambiguous and exact.
- **Time complexity?** O(n) to count, O(k log k) to build the tree (k distinct characters), O(n) to encode.
- **Why synchronized?** Several worker threads add to the same ArrayList; without locking we get a race condition.
- **Checked vs unchecked?** `InvalidTextException` must be handled (user can fix input); `CompressionException` signals a corrupt file or bug.
- **Why is the compressed file sometimes bigger?** The frequency table is stored inside the file; for tiny texts it costs more than it saves.
- **Why ties broken by character?** So compressor and decompressor build exactly the same tree.
- **Where is the history stored?** In memory (ArrayList); it resets when the server restarts.
