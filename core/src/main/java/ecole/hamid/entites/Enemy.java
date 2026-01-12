package ecole.hamid.entites;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;

public class Enemy extends Entity {

    private Player playerTarget; // Le joueur qu'il doit chasser
    private float speed = 40f;   // Il est plus lent que le joueur
    private float detectionZone = 150f; // Distance de vue
    
    private TiledMap map; 

    public Enemy(float x, float y, String texturePath, int frames, Player player) {
        super(x, y, texturePath, frames); 
        this.playerTarget = player;
        this.type = "danger"; // Important pour faire des dégâts
        this.valeur = 10;     // Dégâts qu'il inflige
    }

    public void setMap(TiledMap map) {
        this.map = map;
    }

    @Override
    public void update(float dt) {
        // Je calcule la distance entre moi et le joueur
        float distance = Vector2.dst(this.x, this.y, playerTarget.x, playerTarget.y);
        
        float oldX = x;
        float oldY = y;

        // IA : Si le joueur est assez proche, je le poursuis
        if (distance < detectionZone && distance > 10) {
            float dx = playerTarget.x - this.x;
            float dy = playerTarget.y - this.y;

            // Je normalise le vecteur pour avoir une vitesse constante
            float length = (float) Math.sqrt(dx * dx + dy * dy);
            dx /= length;
            dy /= length;

            this.x += dx * speed * dt;
            this.y += dy * speed * dt;
        }
        
        // Comme le joueur, je vérifie les murs pour pas traverser les arbres
        if (isCellBlocked(x, y) || isCellBlocked(x + width, y) || 
            isCellBlocked(x, y + height) || isCellBlocked(x + width, y + height)) {
            x = oldX;
            y = oldY;
        }

        super.update(dt);
    }

    // Copie de la fonction du joueur pour voir les murs
    private boolean isCellBlocked(float x, float y) {
        if (map == null) return false;
        
        for (MapLayer layer : map.getLayers()) {
            if (layer instanceof TiledMapTileLayer) {
                TiledMapTileLayer tileLayer = (TiledMapTileLayer) layer;
                int cellX = (int) (x / tileLayer.getTileWidth());
                int cellY = (int) (y / tileLayer.getTileHeight());
                
                TiledMapTileLayer.Cell cell = tileLayer.getCell(cellX, cellY);
                if (cell != null && cell.getTile() != null) {
                    if (cell.getTile().getProperties().containsKey("mur") || 
                        cell.getTile().getProperties().containsKey("bloque")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (this.animation != null) {
            TextureRegion currentFrame = this.animation.getKeyFrame(stateTime, true);
            
            // Astuce : je retourne l'image si le joueur est à gauche ou à droite
            boolean joueurEstAGauche = (playerTarget.x < this.x);
            
            if (joueurEstAGauche && !currentFrame.isFlipX()) {
                currentFrame.flip(true, false);
            } 
            else if (!joueurEstAGauche && currentFrame.isFlipX()) {
                currentFrame.flip(true, false);
            }
            
            batch.draw(currentFrame, x, y);
        } else {
            super.draw(batch);
        }
    }
}