package ecole.hamid.entites;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

// C'est la classe "Maman" : le Joueur et les Ennemis héritent de ça
public class Entity {
    
    // Position sur l'écran
    public float x, y;
    // Taille du bonhomme
    protected float width, height;
    // La boite pour les collisions (très important !)
    public Rectangle hitbox;
    
    // Pour l'affichage des images
    protected Texture texture; 
    protected Animation<TextureRegion> animation;
    protected float stateTime; // Compteur pour savoir quelle image afficher
    
    // Infos du jeu (quel type d'objet, combien de dégâts...)
    public String type;
    public int valeur;
    public String message; // Pour les PNJ
    
    // Pour les portes de téléportation
    public String destination;
    public String cible;

    public Entity(float x, float y, String texturePath, int frames) {
        this.x = x;
        this.y = y;
        this.stateTime = 0f;
        this.valeur = 0;
        
        // Si on a une image, on la charge
        if (texturePath != null) {
            this.animation = loadAnimation(texturePath, frames);
            
            // On regarde la taille de la première image pour régler la hitbox
            if (this.animation != null) {
                TextureRegion frame = this.animation.getKeyFrame(0);
                this.width = frame.getRegionWidth();
                this.height = frame.getRegionHeight();
            } else {
                this.width = 16;
                this.height = 16;
            }
        } else {
            // Si pas d'image (ex: mur invisible), on met une taille par défaut
            this.width = 16;
            this.height = 16;
        }
        
        // On crée la boite de collision ici
        this.hitbox = new Rectangle(x, y, width, height);
    }

    // Mise à jour de la position de la hitbox à chaque image
    public void update(float dt) {
        stateTime += dt;
        hitbox.setPosition(x, y);
    }

    // Dessiner le personnage
    public void draw(SpriteBatch batch) {
        if (animation != null) {
            // On récupère la bonne image selon le temps qui passe
            TextureRegion currentFrame = animation.getKeyFrame(stateTime, true);
            batch.draw(currentFrame, x, y);
        }
    }
    
    // Nettoyage de la mémoire quand on quitte
    public void dispose() {
        if (texture != null) texture.dispose();
    }

    // Ma fonction pour charger les animations
    // Elle est capable de gérer soit une feuille de sprites, soit des fichiers séparés (1.png, 2.png...)
    protected Animation<TextureRegion> loadAnimation(String path, int frames) {
        Array<TextureRegion> keyFrames = new Array<TextureRegion>();
        
        // Est-ce qu'il y a un fichier "nom1.png" ?
        boolean modeFichiersSepares = Gdx.files.internal(path + "1.png").exists();
        
        if (modeFichiersSepares) {
            // Si oui, on charge les images une par une
            for (int i = 1; i <= frames; i++) {
                try {
                    Texture t = new Texture(path + i + ".png");
                    t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest); // Pour que ce soit net
                    if (this.texture == null) this.texture = t; 
                    keyFrames.add(new TextureRegion(t));
                } catch (Exception e) { }
            }
        } 
        else {
            // Sinon, on coupe l'image en morceaux (comme pour les tilesets)
            String fullPath = path.endsWith(".png") ? path : path + ".png";
            
            if (Gdx.files.internal(fullPath).exists()) {
                Texture sheet = new Texture(fullPath);
                this.texture = sheet;
                sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                
                TextureRegion[][] tmp = TextureRegion.split(sheet, sheet.getWidth() / frames, sheet.getHeight());
                for (TextureRegion frame : tmp[0]) {
                    keyFrames.add(frame);
                }
            }
        }
        
        // Si ça a raté, on renvoie rien pour pas faire planter le jeu
        if (keyFrames.size == 0) return null;
        
        return new Animation<TextureRegion>(0.15f, keyFrames, Animation.PlayMode.LOOP);
    }
}