package ecole.hamid;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap; 
import com.badlogic.gdx.graphics.Texture; 
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.MathUtils;

import ecole.hamid.entites.EntityManager;
import ecole.hamid.entites.MapLoader;
import ecole.hamid.entites.Player;

public class Main extends ApplicationAdapter {
    
    public static Main instance;

    SpriteBatch batch;
    OrthographicCamera camera;
    BitmapFont font; // Pour écrire du texte
    
    // Texture pour le fond noir des dialogues
    Texture boiteDialogue; 

    TiledMap map;
    OrthogonalTiledMapRenderer mapRenderer;
    
    EntityManager engine;
    Player player;

    @Override
    public void create() {
        instance = this; 
        batch = new SpriteBatch();
        font = new BitmapFont(); 
        font.getData().setScale(2.0f); // Taille du texte

        // Je crée un pixel blanc tout simple que je colorierai en noir plus tard
        // C'est plus pratique que de charger une image exprès
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        boiteDialogue = new Texture(pixmap); 
        pixmap.dispose(); 

        // Configuration de la caméra (zoom)
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 400, 240);

        engine = EntityManager.getInstance();
        player = new Player(0, 0); 

        // On lance le premier niveau
        changeLevel("carte.tmx", null);
    }

    // Fonction pour changer de niveau et choisir où on apparait
    public void changeLevel(String mapName, String pointDeSpawn) {
        try {
            if (map != null) map.dispose();
            engine.reset();
            
            // Si on meurt, on remet la vie à 100
            if (pointDeSpawn == null) player.pv = 100; 
            
            map = new TmxMapLoader().load("map/" + mapName);
            mapRenderer = new OrthogonalTiledMapRenderer(map);
            
            player.setMap(map);
            engine.addEntity(player);
            
            // Chargement des objets depuis Tiled
            MapLoader.loadEntities(map, engine, player, pointDeSpawn);
            
        } catch (Exception e) {
            System.err.println("Erreur : Impossible de charger " + mapName);
            e.printStackTrace();
        }
    }

    @Override
    public void render() {
        // On nettoie l'écran (fond noir)
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        float dt = Gdx.graphics.getDeltaTime();

        // Mises à jour logique
        engine.update(dt);
        engine.checkCollisions(player);

        // La caméra suit le joueur mais ne sort pas de la carte
        if (map.getLayers().getCount() > 0) {
            TiledMapTileLayer layer = (TiledMapTileLayer) map.getLayers().get(0);
            float mapW = layer.getWidth() * layer.getTileWidth();
            float mapH = layer.getHeight() * layer.getTileHeight();
            float camX = MathUtils.clamp(player.x, camera.viewportWidth / 2, mapW - camera.viewportWidth / 2);
            float camY = MathUtils.clamp(player.y, camera.viewportHeight / 2, mapH - camera.viewportHeight / 2);
            camera.position.set(camX, camY, 0);
        }
        camera.update();

        // Dessin de la carte
        mapRenderer.setView(camera);
        mapRenderer.render();

        // Dessin des entités
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        engine.draw(batch);
        batch.end();
        
        // --- INTERFACE (Barre de vie et Textes) ---
        // On remet la caméra en mode "Interface" (fixe sur l'écran)
        batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.begin();
        
        // 1. Affichage de la vie
        font.setColor(Color.WHITE);
        font.draw(batch, "PV: " + player.pv + "%", 20, Gdx.graphics.getHeight() - 20);
        
        // 2. Gestion des dialogues
        if (engine.currentMessage != null) {
            // Fond noir transparent
            batch.setColor(0, 0, 0, 0.7f); 
            batch.draw(boiteDialogue, 0, 0, Gdx.graphics.getWidth(), 150);
            
            // Texte blanc
            batch.setColor(Color.WHITE);
            font.setColor(Color.WHITE);
            font.draw(batch, engine.currentMessage, 40, 100);
            
            // Petite aide
            font.getData().setScale(1.2f);
            font.draw(batch, "(Eloigne-toi pour fermer)", 40, 40);
            font.getData().setScale(2.0f); 
        } 
        else if (engine.pnjProche) {
            // Indication pour dire au joueur qu'il peut parler
            font.getData().setScale(1.5f);
            font.setColor(Color.YELLOW);
            font.draw(batch, "[E] Parler", Gdx.graphics.getWidth()/2 - 50, 100);
            font.getData().setScale(2.0f);
        }
        
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        map.dispose();
        font.dispose();
        if(boiteDialogue != null) boiteDialogue.dispose();
    }
}