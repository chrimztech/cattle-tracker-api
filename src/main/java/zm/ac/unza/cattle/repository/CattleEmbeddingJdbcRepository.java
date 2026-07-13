package zm.ac.unza.cattle.repository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Array;
import java.sql.PreparedStatement;
import java.util.List;

@Slf4j
@Repository
@RequiredArgsConstructor
public class CattleEmbeddingJdbcRepository {

    private final JdbcTemplate jdbc;

    @PostConstruct
    public void ensureTableExists() {
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS cattle_embeddings (
                id          TEXT PRIMARY KEY DEFAULT gen_random_uuid()::text,
                cattle_id   TEXT NOT NULL,
                image_id    TEXT,
                embedding   DOUBLE PRECISION[] NOT NULL,
                model_version VARCHAR(100),
                source_type   VARCHAR(50) DEFAULT 'REGISTRATION',
                created_at    TIMESTAMP DEFAULT now()
            )
            """);
        jdbc.execute(
            "CREATE INDEX IF NOT EXISTS idx_cattle_emb_cattle_id ON cattle_embeddings(cattle_id)"
        );
        log.info("cattle_embeddings table ready");
    }

    public void save(String cattleId, String imageId, double[] embedding, String modelVersion) {
        String sql = """
            INSERT INTO cattle_embeddings
                (cattle_id, image_id, embedding, model_version, source_type, created_at)
            VALUES (?, ?, ?, ?, 'REGISTRATION', now())
            """;
        jdbc.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, cattleId);
            ps.setString(2, imageId);
            Array arr = conn.createArrayOf("float8", boxed(embedding));
            ps.setArray(3, arr);
            ps.setString(4, modelVersion);
            return ps;
        });
    }

    public List<EmbeddingRecord> findAll() {
        return jdbc.query(
            "SELECT id, cattle_id, embedding, model_version FROM cattle_embeddings ORDER BY created_at DESC",
            (rs, rowNum) -> {
                Array arr = rs.getArray("embedding");
                return new EmbeddingRecord(
                    rs.getString("id"),
                    rs.getString("cattle_id"),
                    unboxed((Double[]) arr.getArray()),
                    rs.getString("model_version")
                );
            }
        );
    }

    public List<EmbeddingRecord> findByCattleId(String cattleId) {
        return jdbc.query(
            "SELECT id, cattle_id, embedding, model_version FROM cattle_embeddings WHERE cattle_id = ?",
            (rs, rowNum) -> {
                Array arr = rs.getArray("embedding");
                return new EmbeddingRecord(
                    rs.getString("id"),
                    rs.getString("cattle_id"),
                    unboxed((Double[]) arr.getArray()),
                    rs.getString("model_version")
                );
            },
            cattleId
        );
    }

    public int deleteByCattleId(String cattleId) {
        return jdbc.update("DELETE FROM cattle_embeddings WHERE cattle_id = ?", cattleId);
    }

    public long count() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM cattle_embeddings", Long.class);
        return n != null ? n : 0;
    }

    public long countByCattleId(String cattleId) {
        Long n = jdbc.queryForObject(
            "SELECT COUNT(*) FROM cattle_embeddings WHERE cattle_id = ?", Long.class, cattleId);
        return n != null ? n : 0;
    }

    private static Double[] boxed(double[] arr) {
        Double[] out = new Double[arr.length];
        for (int i = 0; i < arr.length; i++) out[i] = arr[i];
        return out;
    }

    private static double[] unboxed(Double[] arr) {
        double[] out = new double[arr.length];
        for (int i = 0; i < arr.length; i++) out[i] = arr[i];
        return out;
    }

    public record EmbeddingRecord(String id, String cattleId, double[] embedding, String modelVersion) {}
}
