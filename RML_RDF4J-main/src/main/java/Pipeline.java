public class Pipeline {

    public static void main(String[] args) throws Exception {
        String rmlFile = "mappings.ttl";
        String rmlOutputFile = "matches.ttl";
        String enrichedFile = "matches-enriched.ttl";
        String repositoryName = "InternationalMatches";

        RMLMapping m = new RMLMapping();
        m.start(rmlFile, rmlOutputFile);

        EnrichMatches e = new EnrichMatches();
        e.start(rmlOutputFile, enrichedFile);

        Repository r = new Repository();
        r.start(repositoryName, enrichedFile);
    }
}
