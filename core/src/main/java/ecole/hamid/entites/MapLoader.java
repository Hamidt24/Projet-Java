package ecole.hamid.entites;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;

public class MapLoader {

    public static void loadEntities(TiledMap map, EntityManager engine, Player player, String targetSpawn) {
        
        System.out.println("Chargement de la carte... Spawn prévu : " + targetSpawn);

        for (MapLayer layer : map.getLayers()) {
            for (MapObject object : layer.getObjects()) {
                
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    float x = rect.x;
                    float y = rect.y;
                    
                    String type = (String) object.getProperties().get("type");
                    String name = object.getName();
                    
                    // --- GESTION DU SPAWN ---
                    boolean isSpawn = false;
                    if (targetSpawn != null) {
                        if (targetSpawn.equals(name)) isSpawn = true;
                    } else {
                        if ("player_start".equals(type) || "player_start".equals(name) || "depart".equals(type)) {
                            isSpawn = true;
                        }
                    }

                    if (isSpawn) {
                        player.x = x;
                        player.y = y;
                        player.hitbox.setPosition(x, y);
                        continue; 
                    }

                    // --- CREATION DES ENTITES ---
                    String texture = (String) object.getProperties().get("texture");
                    
                    // Nettoyage du nom de texture
                    if (texture != null) {
                        if (texture.endsWith(".png")) texture = texture.replace(".png", "");
                        if (texture.endsWith("1")) texture = texture.substring(0, texture.length() - 1);
                    }

                    int frames = 1;
                    if (object.getProperties().containsKey("frames")) frames = (int)object.getProperties().get("frames");
                    
                    int valeur = 0;
                    if (object.getProperties().containsKey("valeur")) valeur = (int)object.getProperties().get("valeur");
                    
                    String message = (String) object.getProperties().get("message");
                    String destination = (String) object.getProperties().get("destination");
                    String cible = (String) object.getProperties().get("cible");

                    Entity e = null;
                    
                    if ("ennemi".equals(type)) {
                        if (frames == 1) frames = 4;
                        Enemy enemy = new Enemy(x, y, texture, frames, player);
                        enemy.setMap(map); 
                        e = enemy;
                    } 
                    else if (type != null) { 
                        e = new Entity(x, y, texture, frames);
                        e.type = type;
                        
                        // --- CORRECTION IMPORTANTE ICI ---
                        // Si l'objet n'a pas d'image (comme un téléporteur invisible),
                        // on force sa taille pour qu'elle soit égale au rectangle dessiné dans Tiled.
                        if (texture == null) {
                            e.width = rect.width;
                            e.height = rect.height;
                            e.hitbox.setSize(rect.width, rect.height);
                        }
                    }
                    
                    if (e != null) {
                        if (valeur != 0) e.valeur = valeur;
                        e.message = message;
                        e.destination = destination;
                        e.cible = cible; 
                        
                        engine.addEntity(e);
                    }
                }
            }
        }
    }
}