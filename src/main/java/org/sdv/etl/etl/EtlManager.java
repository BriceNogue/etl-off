package org.sdv.etl.etl;

import org.sdv.etl.dao.*;
import org.sdv.etl.domain.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

/**
 * Orchestrateur ETL en 3 phases :
 * <ol>
 *   <li>Parse / nettoyage (CPU, Virtual Threads)</li>
 *   <li>Chargement des entités de référence (catégories, marques, ingrédients…)</li>
 *   <li>Assemblage et insertion batch des produits</li>
 * </ol>
 */
@Component
public class EtlManager {

    private static final int BATCH_SIZE = 1000;

    private final ProduitDao produitDao;
    private final CategorieDao categorieDao;
    private final MarqueDao marqueDao;
    private final IngredientDao ingredientDao;
    private final AllergeneDao allergeneDao;
    private final AdditifDao additifDao;
    private final LineProcessor lineProcessor;
    private final TransactionTemplate transactionTemplate;

    private final Map<String, Categorie> categorieCache = new ConcurrentHashMap<>();
    private final Map<String, Marque> marqueCache = new ConcurrentHashMap<>();
    private final Map<String, Ingredient> ingredientCache = new ConcurrentHashMap<>();
    private final Map<String, Allergene> allergeneCache = new ConcurrentHashMap<>();
    private final Map<String, Additif> additifCache = new ConcurrentHashMap<>();

    public EtlManager(ProduitDao produitDao, CategorieDao categorieDao, MarqueDao marqueDao,
                      IngredientDao ingredientDao, AllergeneDao allergeneDao, AdditifDao additifDao,
                      LineProcessor lineProcessor, PlatformTransactionManager transactionManager) {
        this.produitDao = produitDao;
        this.categorieDao = categorieDao;
        this.marqueDao = marqueDao;
        this.ingredientDao = ingredientDao;
        this.allergeneDao = allergeneDao;
        this.additifDao = additifDao;
        this.lineProcessor = lineProcessor;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public void executionEtl(String csvFilePath) {
        System.out.println("=========================================================");
        System.out.println("🚀 DÉBUT DE L'INGESTION MASSIVE OPEN FOOD FACTS");
        System.out.println("=========================================================");

        long globalStart = System.currentTimeMillis();

        // --- PHASE 1 : parse / nettoyage (sans BDD) ---
        System.out.println("📖 PHASE 1 — Lecture et nettoyage du CSV…");
        long parseStart = System.currentTimeMillis();
        List<ParsedLine> parsedLines = parseFile(csvFilePath);
        long parseMs = System.currentTimeMillis() - parseStart;
        System.out.printf("✅ Phase 1 terminée : %d lignes nettoyées en %d ms%n%n",
                parsedLines.size(), parseMs);

        // --- PHASE 2 : entités de référence ---
        System.out.println("🔗 PHASE 2 — Chargement des références (catégories, marques, ingrédients…)…");
        long refStart = System.currentTimeMillis();
        transactionTemplate.executeWithoutResult(status -> loadAllReferences(parsedLines));
        long refMs = System.currentTimeMillis() - refStart;
        System.out.printf("✅ Phase 2 terminée : %d catégories, %d marques, %d ingrédients, %d allergènes, %d additifs en %d ms%n%n",
                categorieCache.size(), marqueCache.size(), ingredientCache.size(),
                allergeneCache.size(), additifCache.size(), refMs);

        // --- PHASE 3 : produits ---
        System.out.println("💾 PHASE 3 — Insertion batch des produits…");
        long loadStart = System.currentTimeMillis();
        AtomicLong produitsInseres = new AtomicLong();
        ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor();
        timer.scheduleAtFixedRate(() -> {
            long elapsed = (System.currentTimeMillis() - loadStart) / 1000;
            System.out.printf("⏱️ [Phase 3 — %ds] -> Produits insérés : %d / %d%n",
                    elapsed, produitsInseres.get(), parsedLines.size());
        }, 1, 1, TimeUnit.SECONDS);

        long produitsSauvegardes = loadProducts(parsedLines, produitsInseres);
        timer.shutdown();
        long loadMs = System.currentTimeMillis() - loadStart;

        long totalMs = System.currentTimeMillis() - globalStart;

        System.out.println("=========================================================");
        System.out.println("✅ INGESTION TERMINÉE AVEC SUCCÈS !");
        System.out.printf("⏱️ Temps total        : %d ms (%d s)%n", totalMs, totalMs / 1000);
        System.out.printf("   ├─ Phase 1 (parse) : %d ms%n", parseMs);
        System.out.printf("   ├─ Phase 2 (réf.)  : %d ms%n", refMs);
        System.out.printf("   └─ Phase 3 (load)  : %d ms%n", loadMs);
        System.out.printf("📊 Lignes traitées    : %d%n", parsedLines.size());
        System.out.printf("📦 Produits en BDD    : %d%n", produitsSauvegardes);
        System.out.println("=========================================================");
    }

    private List<ParsedLine> parseFile(String csvFilePath) throws RuntimeException {
        List<ParsedLine> results = Collections.synchronizedList(new ArrayList<>());

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
             BufferedReader br = new BufferedReader(new FileReader(csvFilePath))) {

            br.readLine();
            String ligne;
            while ((ligne = br.readLine()) != null) {
                final String currentLine = ligne;
                executor.submit(() -> {
                    ParsedLine parsed = lineProcessor.parse(currentLine);
                    if (parsed != null) {
                        results.add(parsed);
                    }
                });
            }
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.HOURS);

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du parsing CSV", e);
        }

        return results;
    }

    private void loadAllReferences(List<ParsedLine> lines) {
        Set<String> categories = new HashSet<>();
        Set<String> marques = new HashSet<>();
        Set<String> ingredients = new HashSet<>();
        Set<String> allergenes = new HashSet<>();
        Set<String> additifs = new HashSet<>();

        for (ParsedLine line : lines) {
            if (!line.categorie().isEmpty()) categories.add(line.categorie());
            if (!line.marque().isEmpty()) marques.add(line.marque());
            ingredients.addAll(line.ingredients());
            allergenes.addAll(line.allergenes());
            additifs.addAll(line.additifs());
        }

        preload(categories, categorieCache, Categorie::new, categorieDao::saveAll, Categorie::getNom);
        preload(marques, marqueCache, Marque::new, marqueDao::saveAll, Marque::getNom);
        preload(ingredients, ingredientCache, Ingredient::new, ingredientDao::saveAll, Ingredient::getNom);
        preload(allergenes, allergeneCache, Allergene::new, allergeneDao::saveAll, Allergene::getNom);
        preload(additifs, additifCache, Additif::new, additifDao::saveAll, Additif::getNom);
    }

    /**
     * Insertion batch des références (base vide au démarrage avec {@code ddl-auto=create-drop}).
     */
    private <T> void preload(Set<String> names,
                               Map<String, T> cache,
                               Function<String, T> factory,
                               Function<List<T>, List<T>> batchSaver,
                               Function<T, String> nameGetter) {
        if (names.isEmpty()) {
            return;
        }
        List<T> entities = names.stream().sorted().map(factory).toList();
        for (T saved : batchSaver.apply(entities)) {
            cache.put(nameGetter.apply(saved), saved);
        }
    }

    private long loadProducts(List<ParsedLine> lines, AtomicLong counter) {
        BlockingQueue<Produit> queue = new LinkedBlockingQueue<>();
        Thread writer = Thread.ofVirtual().start(() -> batchWrite(queue, counter));

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (ParsedLine parsed : lines) {
                executor.submit(() -> {
                    try {
                        Produit produit = lineProcessor.toProduit(parsed,
                                categorieCache, marqueCache, ingredientCache, allergeneCache, additifCache);
                        queue.put(produit);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.HOURS);

            queue.put(new PoisonPillProduit());
            writer.join();

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du chargement des produits", e);
        }

        return counter.get();
    }

    private void batchWrite(BlockingQueue<Produit> queue, AtomicLong counter) {
        List<Produit> batch = new ArrayList<>(BATCH_SIZE);

        while (true) {
            try {
                Produit p = queue.poll(50, TimeUnit.MILLISECONDS);
                if (p instanceof PoisonPillProduit) {
                    flushBatch(batch, counter);
                    break;
                }
                if (p != null) {
                    batch.add(p);
                    if (batch.size() >= BATCH_SIZE) {
                        flushBatch(batch, counter);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void flushBatch(List<Produit> batch, AtomicLong counter) {
        if (!batch.isEmpty()) {
            produitDao.saveAll(batch);
            counter.addAndGet(batch.size());
            batch.clear();
        }
    }

    private static class PoisonPillProduit extends Produit {
    }
}
