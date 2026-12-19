package homework.DZ_17.src.main.model;

public class Note {
    private long id;
    private String title;
    private String body;
    private String category;
    private String date;
    private int color;

    public Note() {
        this("", "", "ЛИЧНОЕ", "", 0xFFFFFFFF);
    }

    public Note(String title, String body, String category, String date, int color) {
        this.title = title;
        this.body = body;
        this.category = category;
        this.date = date;
        this.color = color;
    }

    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }
    
    public void setBody(String body) {
        this.body = body;
    }

    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }

    public String getDate() {
        return date;
    }
    
    public void setDate(String date) {
        this.date = date;
    }

    public int getColor() {
        return color;
    }
    public void setColor(int color) {
        this.color = color;
    }
}
