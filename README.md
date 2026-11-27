# Drop-Tracker
A simple GUI that allows the user to track their loot matrix in Activision's Call of Duty. A .txt file may be exported to provide a drop history to the user.

Running it from source:

javac DropTracker.java

java DropTracker


Built with Javac 17.0.14.
Java major version 61 (Java 17.)

**Known Issues**
- "Carpenter," since they can be disabled in-game after being made available, can be deselected after enablement, which removes the most recent instance of it from the drop cycle, ruining the tracking accuracy of the drop sequence.

**Upcoming Features**
- Probability of specific drop by end of round
- “Double Drop”: when you get the same drop consecutively
  - Counter and probability
