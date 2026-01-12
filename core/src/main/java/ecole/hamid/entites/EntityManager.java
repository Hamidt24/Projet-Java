package ecole.hamid.entites;

import java.util.ArrayList;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import ecole.hamid.Main;

// Classe Singleton (il n'y en a qu'une seule dans tout le jeu)
public class EntityManager {

    private static EntityManager instance;
    private EntityManager() {
        this.entites = new ArrayList<Entity>();
    }
    // Pour récupérer l'instance unique
    public static EntityManager getInstance() {
        if (instance == null) instance = new EntityManager();
        return instance;
    }

    // Ma liste de toutes les entités
    private ArrayList<Entity> entites;
    
    public String currentMessage = null; // Le message affiché à l'écran
    public boolean pnjProche = false;    // Si je peux parler ou non

    // Tout effacer quand on change de carte
    public void reset() {
        entites.clear();
        currentMessage = null;
        pnjProche = false;
    }

    public void addEntity(Entity e) { entites.add(e); }

    public void update(float dt) {
        for (Entity e : entites) e.update(dt);
    }

    // --- C'est ici que je gère toutes les collisions ---
    public void checkCollisions(Player player) {
        boolean contactTrouve = false;

        // Je crée une zone un peu plus grande autour du joueur pour détecter les PNJ
        // Ça permet de parler sans être collé au pixel près
        Rectangle zoneInteraction = new Rectangle(
            player.x - 5, 
            player.y - 5, 
            player.width + 10, 
            player.height + 10
        );

        // Je parcours la liste à l'envers pour pouvoir supprimer des objets sans bug
        for (int i = entites.size() - 1; i >= 0; i--) {
            Entity e = entites.get(i);
            if (e == player) continue;

            // CAS 1 : Je marche physiquement sur l'objet
            if (player.hitbox.overlaps(e.hitbox)) {
                
                // Objet à ramasser
                if ("ramassable".equals(e.type)) {
                    System.out.println("J'ai gagné : " + e.valeur);
                    entites.remove(i);
                }
                
                // Ennemi ou piège
                else if ("danger".equals(e.type)) {
                    if (player.invincibilityTimer > 0) continue; // Si je suis invincible, rien ne se passe
                    
                    player.pv -= e.valeur; // Je perds de la vie
                    
                    // Game Over
                    if (player.pv <= 0) {
                        Main.instance.changeLevel("carte.tmx", null); 
                        return;
                    }
                    player.invincibilityTimer = 1.0f; // Je deviens invincible 1 seconde
                    
                    // Petit effet de recul quand on est touché
                    float dx = player.x - e.x;
                    float dy = player.y - e.y;
                    if (!player.isCellBlocked(player.x + dx, player.y + dy)) {
                         player.x += dx > 0 ? 10 : -10;
                    }
                }
                
                // Téléporteur
                else if ("teleport".equals(e.type)) {
                    if (e.destination != null) {
                        Main.instance.changeLevel(e.destination, e.cible);
                        return;
                    }
                }
            }

            // CAS 2 : Interaction avec PNJ (Touche E)
            if ("pnj".equals(e.type)) {
                // Je vérifie si ma zone élargie touche le PNJ
                if (zoneInteraction.overlaps(e.hitbox)) {
                    contactTrouve = true;
                    // Si j'appuie sur E, j'affiche le message
                    if (Gdx.input.isKeyJustPressed(Keys.E)) {
                        if (e.message != null) currentMessage = e.message;
                    }
                }
            }
        }
        
        this.pnjProche = contactTrouve;
        
        // Si je m'éloigne, le message disparait
        if (!contactTrouve) {
            currentMessage = null;
        }
    }

    // Fonction pour empêcher le joueur de traverser les PNJ (Solidité)
    public boolean isSolidEntity(Player player) {
        for (Entity e : entites) {
            if (e == player) continue;
            
            if ("pnj".equals(e.type)) {
                if (player.hitbox.overlaps(e.hitbox)) {
                    return true; // Il y a obstacle !
                }
            }
        }
        return false;
    }

    public void draw(SpriteBatch batch) {
        for (Entity e : entites) e.draw(batch);
    }
    
    public void dispose() {
        for (Entity e : entites) e.dispose();
    }
}