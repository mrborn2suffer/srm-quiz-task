This is a Java backend application to take responses, evaluate them and show them for leaderboard result.

- Problem solved : 

This project grabs the score data 10 times, ignores any duplicate messages, totals up everyonw's points, and submits the final leaderboard score.

- Tech Stack :

1. Java
2. Maven
3. Jackson binding for JSON parsing etc

- Core Logic & Approach :

1. The system executes 10 GET requests sequentially while maintaining a 5-second delay between each poll.

2. Duplicate events are ignored by generating a composite key. This key is stored in a HashSet. If an incoming key is already present in the set, the event is skipped.
3. A HashMap is used to keep a running total of scores for each participant. getOrDefault() is used to cleanly handle value insertions if they are not already present.
4. The final Map is converted into a List and sort in descending order based on the totalScore.
5. The final leaderboard is converted back into JSON and submitted through a POST request.

- Run :

1. Clone the repo.
2. Run in pom.xml:
   ```bash
   mvn clean install

   THANK YOU !
