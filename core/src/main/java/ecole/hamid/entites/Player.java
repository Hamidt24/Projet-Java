package ecole.hamid.entites;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;

public class Player extends Entity {

    private float speed = 100f; // Vitesse de déplacement
    private TiledMap map; 

    // Les 4 animations pour les directions
    private Animation<TextureRegion> animBas;
    private Animation<TextureRegion> animHaut;
    private Animation<TextureRegion> animGauche;
    private Animation<TextureRegion> animDroite;
    
    // Pour ne pas mourir tout de suite après un coup
    public float invincibilityTimer = 0f;
    public int pv = 100;

    public Player(float x, float y) {
        // J'appelle le constructeur de Entity
        // Je mets "2" frames car j'ai 2 images pour marcher
        super(x, y, "anim/bas", 2); 
        this.type = "player";

        // Chargement des autres directions
        this.animBas    = this.animation;
        this.animHaut   = loadAnimation("anim/haut", 2);
        this.animGauche = loadAnimation("anim/gauche", 2);
        this.animDroite = loadAnimation("anim/droite", 2);
    }

    public void setMap(TiledMap map) {
        this.map = map;
    }

    @Override
    public void update(float dt) {
        // Si je suis invincible, je diminue le compteur
        if (invincibilityTimer > 0) invincibilityTimer -= dt;

        // Je sauvegarde ma position actuelle au cas où je dois annuler le mouvement
        float oldX = x;
        float oldY = y;
        boolean isMoving = false;

        // --- GESTION DES TOUCHES (Flèches ou ZQSD) ---
        if (Gdx.input.isKeyPressed(Keys.LEFT) || Gdx.input.isKeyPressed(Keys.Q)) {
            x -= speed * dt;
            this.animation = animGauche;
            isMoving = true;
        }
        else if (Gdx.input.isKeyPressed(Keys.RIGHT) || Gdx.input.isKeyPressed(Keys.D)) {
            x += speed * dt;
            this.animation = animDroite;
            isMoving = true;
        }
        else if (Gdx.input.isKeyPressed(Keys.UP) || Gdx.input.isKeyPressed(Keys.Z)) {
            y += speed * dt;
            this.animation = animHaut;
            isMoving = true;
        }
        else if (Gdx.input.isKeyPressed(Keys.DOWN) || Gdx.input.isKeyPressed(Keys.S)) {
            y -= speed * dt;
            this.animation = animBas;
            isMoving = true;
        }

        // Si je bouge pas, je reset l'animation
        if (!isMoving) stateTime = 0;

        // Je mets à jour ma hitbox avec la nouvelle position
        hitbox.setPosition(x, y);

        // --- COLLISIONS ---
        // 1. Je vérifie si je tape dans un MUR (propriété "bloque" dans Tiled)
        boolean toucheMur = isCellBlocked(x, y) || isCellBlocked(x + width, y) || 
                            isCellBlocked(x, y + height) || isCellBlocked(x + width, y + height);
        
        // 2. Je vérifie si je tape dans un PNJ (pour pas passer à travers)
        boolean touchePNJ = EntityManager.getInstance().isSolidEntity(this);

        // Si je touche un truc, je reviens à mon ancienne position
        if (toucheMur || touchePNJ) {
            x = oldX;
            y = oldY;
            hitbox.setPosition(x, y);
        }

        super.update(dt);
    }
    
    @Override
    public void draw(SpriteBatch batch) {
        // Si je suis touché, je clignote en rouge
        if (invincibilityTimer > 0) batch.setColor(1, 0, 0, 0.5f); 
        super.draw(batch);
        batch.setColor(Color.WHITE); // Je remets la couleur normale
    }

    // Fonction pour vérifier les propriétés des tuiles de la carte
    public boolean isCellBlocked(float x, float y) {
        if (map == null) return false;
        
        // Je parcours les calques de la map
        for (MapLayer layer : map.getLayers()) {
            if (layer instanceof TiledMapTileLayer) {
                TiledMapTileLayer tileLayer = (TiledMapTileLayer) layer;
                // Je convertis ma position (pixels) en position grille (cases)
                int cellX = (int) (x / tileLayer.getTileWidth());
                int cellY = (int) (y / tileLayer.getTileHeight());
                
                TiledMapTileLayer.Cell cell = tileLayer.getCell(cellX, cellY);
                if (cell != null && cell.getTile() != null) {
                    // Si la case a la propriété "mur" ou "bloque", c'est bloqué !
                    if (cell.getTile().getProperties().containsKey("mur") || 
                        cell.getTile().getProperties().containsKey("bloque")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}