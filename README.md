# Path Finding Visualizer
**Path finding visualizer** is a **JavaFX** based application which finds a path from a starting point to an ending point using path finding algorithms. Used algorithms are **BFS**, **DFS** and **DIJKSTRA**.

# Read this before you start
1. Most of the text are buttons. **Single Click** the **Start!**, **Confirm!** and **Resize** buttons and the **chip types**, and **Double Click** the **algorithm names** and the **utilities** to execute what the text says.
2. If you do an invalid action, a alert will be popped on the **Top-Center** of the screen with respective message.
3. If the grid overlaps with the texts around the screen, please click **Resize** and choose a smaller size.

# Zine Cover
![Zine Image](images/zine.jpg)
The **zine pdf** format is available in the /images.

# Algorithms
1. BFS and DFS treat mud like an empty cell. Only Dijkstra treats it as expensive.
2. All algorithms move in 8 directions. For BFS and DFS all moves are equal cost but for DIJKSTRA a straight step cost 1 while a diagonal cost sqrt(2) and entering a mud cell costs 5 times as much.

# Controls
1. When you move your cursor above any text and if it gets dimmed it is a **Button**. **Double Click** it to continue the **action**.
2. **Single Click** on the chip type picker to select a chip type. (The one present in the **bottom-center** of the screen)
3. **Double or more clicks** will deselect the selected chip type. (The one present in the **bottom-center** of the screen)
4. **Double Click** on the grid cell with a selected chip type to place it. (The one present in the **Center** of the screen.)
5. **Triple Click** on the grid cell to remove the placed markings/chip type. (The one present in the **Center** of the screen.)

# Utilities
The names presented here in the highlighted words are what you need to search for in the application to do the respective action.
- **Clear All**: clears all the markings from the grid.
- **Clear Path and Visited**: It clears the markings produced by the search algorithm back to empty cell.
- **Random Walls**: It randomly places walls in the grid. It doesn't place wall when the cell is either occupied by start or end markings.
- **Random Muds**: It randomly places muds in the grid. It doesn't place mud when the cell is either occupied by start or end markings.

*(Note: running **Random Walls** or **Random Muds** replaces all previously placed markings except **Start** and **End**)*

# How to?
1. After clicking the **Start** button, you will be prompted to enter the desired **row** and **col** count, after entering, click the **Confirm!** button.
2. A grid will be created based on the entered row and col count.
3. A grid cell can be **marked/colored** with a type by selecting a chip type from the **Chip type picker**. (Here, the picker means the one present in the **Bottom-Center** of the screen, which is a row of colored circles with labels. Some chip types, like **PATH** and **VISITED**, can't be picked. Trying to pick them will raise an alert.)
4. On the left, some basic utils are provided for marking the cell.
5. On the right, three algorithms are provided for finding the path from the start to the end.
6. Any **alerts** will be displayed on the **top center** of the screen.
7. Place **Start** and **End** on the grid to start using the **search algorithms**.

*(Note: If the grid overlaps with other buttons, Please resize it to a smaller size)*

# Setup
1. Clone the repo
```bash
git clone https://github.com/Blunt444/pathFindingVisualizer.git
```
2. cd to the root
```bash
cd pathFindingVisualizer
```
3. open up a terminal and run
```bash 
mvn clean javafx:run
```

# How to run the release
1. Download the release(Only for windows available so far).
2. Extract it to your preferred location.
3. Open the folder PathFindingVisualizer/PathFindingVisualizer and look for a **PathFindingVisualizer.exe** file.
4. Double click it to run.5. If windows defender stopped you, just click **More Info** and Click **Run anyway**.
5. If windows defender blocks the application, click **More Info** and then click **Run anyway** to launch it.

# Prerequisites for building the source
- Java 21
- Maven

# Known Limitations
- The search animation paints over mud cells, so mud crossed by a search is lost after the run.

# License
The source code is licensed under the [MIT License](LICENSE).

# Photos from project in live

![demo 1](images/demo1.png)
![demo 2](images/demo2.png)