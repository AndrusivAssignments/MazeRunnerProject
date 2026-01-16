package de.tum.cit.fop.maze.game.gamedata;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.Array;
public class AchievementManager
{
    public static class Achievement
    {
        public String id;
        public String title;
        public String description;
        public boolean unlocked=false;
        public int currentCount;
        public int targetCount;
    }
    public static AchievementManager instance;
    private Array<Achievement> achievements;
    private Preferences prefs;
    public Array<Achievement> getAchievements()
    {
        return this.achievements;
    }
    private AchievementManager()
    {
        prefs=Gdx.app.getPreferences("MazeAchievements");
        Json json= new Json();
        //Load the definitions from the external file
        achievements=json.fromJson(Array.class,Achievement.class,Gdx.files.internal("achievements.json"));
        //Load saved progress
        for (Achievement a:achievements)
        {
            a.currentCount = prefs.getInteger(a.id + "_count", 0);
            if (a.currentCount < a.targetCount) {
                a.unlocked = false;
                prefs.putBoolean(a.id, false);
            } else {
                a.unlocked = prefs.getBoolean(a.id, false);
            }
        }
        prefs.flush();
    }
    public static AchievementManager getInstance()
    {
        if(instance==null)
        {
            instance=new AchievementManager();
        }
        return  instance;
    }
    //Listener method called by the game events
    public void trigger(String id, int amount)
    {
        for (Achievement a: achievements)
        {

            if(a.id.equals(id)&&!a.unlocked)
            {
                a.currentCount+=amount;
                prefs.putInteger(a.id+ "_count",a.currentCount);
                if(a.currentCount>=a.targetCount)
                {
                    a.unlocked=true;
                    prefs.putBoolean(a.id,true);
                    showNotification(a);
                }
                prefs.flush();
            }
        }
    }
    private void showNotification(Achievement a)
    {
        Gdx.app.log("ACHIEVEMNT UNLOCKED",a.title+ ": "+a.description);
    }
}
