import org.eclipse.rdf4j.model.*;
import org.eclipse.rdf4j.model.impl.SimpleValueFactory;
import org.eclipse.rdf4j.rio.RDFFormat;
import org.eclipse.rdf4j.rio.Rio;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashSet;
import java.util.Set;

public class EnrichMatches {

    public static void main(String[] args) throws Exception {
        new EnrichMatches().start("matches.tt", "matches-enriched.tt");
    }

    public void start(String rmlOutputFile, String enrichedFile) throws Exception {
        ValueFactory vf = SimpleValueFactory.getInstance();

        Model model = Rio.parse(
                new FileInputStream(rmlOutputFile),
                "http://example.com/international-matches/",
                RDFFormat.TURTLE
        );

        String EX = "http://example.com/ontology/";

        IRI homeTeamScore = vf.createIRI(EX, "homeTeamScore");
        IRI awayTeamScore = vf.createIRI(EX, "awayTeamScore");
        IRI goalDifference = vf.createIRI(EX, "goalDifference");
        IRI matchOutcomeCategory = vf.createIRI(EX, "matchOutcomeCategory");

        IRI homeWin = vf.createIRI(EX, "HomeWin");
        IRI awayWin = vf.createIRI(EX, "AwayWin");
        IRI draw = vf.createIRI(EX, "Draw");

        // Copy subjects first, because we will modify the model inside the loop
        Set<Resource> matches = new HashSet<>(model.subjects());

        for (Resource match : matches) {

            Literal homeScoreLiteral = null;
            for (Statement st : model.filter(match, homeTeamScore, null)) {
                if (st.getObject() instanceof Literal) {
                    homeScoreLiteral = (Literal) st.getObject();
                    break;
                }
            }

            Literal awayScoreLiteral = null;
            for (Statement st : model.filter(match, awayTeamScore, null)) {
                if (st.getObject() instanceof Literal) {
                    awayScoreLiteral = (Literal) st.getObject();
                    break;
                }
            }

            if (homeScoreLiteral != null && awayScoreLiteral != null) {
                int homeScore = homeScoreLiteral.intValue();
                int awayScore = awayScoreLiteral.intValue();

                int diff = homeScore - awayScore;
                model.add(match, goalDifference, vf.createLiteral(diff));

                if (homeScore > awayScore) {
                    model.add(match, matchOutcomeCategory, homeWin);
                } else if (homeScore < awayScore) {
                    model.add(match, matchOutcomeCategory, awayWin);
                } else {
                    model.add(match, matchOutcomeCategory, draw);
                }
            }
        }

        Rio.write(
                model,
                new FileOutputStream(enrichedFile),
                RDFFormat.TURTLE
        );

        System.out.println("Enrichment completed. Output written to " + enrichedFile);
    }
}
