import org.eclipse.rdf4j.query.BindingSet;
import org.eclipse.rdf4j.query.TupleQuery;
import org.eclipse.rdf4j.query.TupleQueryResult;
import org.eclipse.rdf4j.repository.RepositoryConnection;
import org.eclipse.rdf4j.repository.http.HTTPRepository;
import org.eclipse.rdf4j.rio.RDFFormat;

import java.io.FileInputStream;
import java.io.IOException;

public class Repository {

    public static void main(String[] args) {
        new Repository().start("InternationalMatches", "matches-enriched.ttl");
    }

    public void start(String repositoryName, String turtleFile) {
        HTTPRepository repository = new HTTPRepository("http://localhost:7200/repositories/" + repositoryName);
        RepositoryConnection connection = repository.getConnection();

        // Clear the repository before we start
        connection.clear();

        connection.begin();

        try {
            // Load ontology
            connection.add(
                    new FileInputStream("ontology.ttl"),
                    "http://example.com/ontology/",
                    RDFFormat.TURTLE
            );

            // Load enriched RDF data
            connection.add(
                    new FileInputStream(turtleFile),
                    "http://example.com/international-matches/",
                    RDFFormat.TURTLE
            );

        } catch (IOException e) {
            e.printStackTrace();
        }

        connection.commit();
        System.out.println("Repository updated with: " + turtleFile + " and ontology.ttl");

        String queryString = "";
        queryString += "PREFIX ex: <http://example.com/ontology/> \n";
        queryString += "SELECT ?match ?homeTeam ?awayTeam ?diff ?outcome \n";
        queryString += "WHERE { \n";
        queryString += "    ?match a ex:Match . \n";
        queryString += "    ?match ex:hasHomeTeam ?homeTeam . \n";
        queryString += "    ?match ex:hasAwayTeam ?awayTeam . \n";
        queryString += "    ?match ex:goalDifference ?diff . \n";
        queryString += "    ?match ex:matchOutcomeCategory ?outcome . \n";
        queryString += "} \n";
        queryString += "LIMIT 20";

        TupleQuery query = connection.prepareTupleQuery(queryString);

        try (TupleQueryResult result = query.evaluate()) {
            for (BindingSet solution : result) {
                System.out.println("Match = " + solution.getValue("match"));
                System.out.println("Home Team = " + solution.getValue("homeTeam"));
                System.out.println("Away Team = " + solution.getValue("awayTeam"));
                System.out.println("Goal Difference = " + solution.getValue("diff"));
                System.out.println("Outcome = " + solution.getValue("outcome"));
                System.out.println();
            }
        }

        connection.close();
        repository.shutDown();
    }
}
