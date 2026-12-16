package project;

import java.util.*;

public class Movie {
    private String url;
    private String title;
    private String type;
    private String genres;
    private String releaseYear;
    private String imdbId;
    private String imdbAverage;
    private String imdbNumVotes;
    private List<String> platform;
    private Map<String, List<String>> platformDilSeçenekleri;


    public Movie(String url, String title, String type, String genres, String releaseYear, String imdbAverage,
                 String imdbNumVotes) {
        this.url = url;
        this.title = title;
        this.type = type;
        this.genres = genres;
        this.releaseYear = releaseYear;
        this.imdbAverage = imdbAverage;
        this.imdbNumVotes = imdbNumVotes;
        this.platform = new ArrayList<>();
        this.platformDilSeçenekleri = new HashMap<>();
    }


    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getGenres() { return genres; }
    public void setGenres(String genres) { this.genres = genres; }

    public String getReleaseYear() { return releaseYear; }
    public void setReleaseYear(String releaseYear) { this.releaseYear = releaseYear; }

    public String getImdbId() { return imdbId; }
    public void setImdbId(String imdbId) { this.imdbId = imdbId; }

    public String getImdbAverage() { return imdbAverage; }
    public void setImdbAverage(String imdbAverage) { this.imdbAverage = imdbAverage; }

    public String getImdbNumVotes() { return imdbNumVotes; }
    public void setImdbNumVotes(String imdbNumVotes) { this.imdbNumVotes = imdbNumVotes; }

    public List<String> getPlatform() { return platform; }
    public void setPlatform(List<String> platform) { this.platform = platform; }
    public void addPlatform(String platform){//platform adı alır ve platform listesine ekler.
        if (platform != null && !platform.trim().isEmpty() && !this.platform.contains(platform)) {
            this.platform.add(platform);
        }
    }
    public void addPlatformDil(String platform, String dil) {//platform ve dil bilgilerini platformDilSeçenekleri mapine ekler.
        platformDilSeçenekleri.putIfAbsent(platform, new ArrayList<>());
        if (!platformDilSeçenekleri.get(platform).contains(dil)) {
            platformDilSeçenekleri.get(platform).add(dil);
        }
    }
    public Map<String, List<String>> getPlatformDilSeçenekleri() {
        return platformDilSeçenekleri;
    }//platformDilSeçenekleri mapini döndürür
    public int getPlatformLength(){
        return platform.size();
    }//platform listesinin uzunluğunu döndürür


    public String display() {//filmin özet bilgilerini string olarak döndürür
        return "Title: " + title +
                "\nType: " + type +
                "\nGenres: " + genres +
                "\n platforms:" + platformNames()+
                "\nPlatform_Language Options: \n" + getFormattedPlatformCountries();
    }
    public String getFormattedPlatformCountries() {//platformDilSeçeneklerindeki datayı bir string olarak döndürür.
        String result = "";
        for (Map.Entry<String, List<String>> entry : platformDilSeçenekleri.entrySet()) {
            String platform = entry.getKey();
            List<String> countries = entry.getValue();
            result += platform + " ---> " + String.join(",", countries) + "\n";
        }
        return result.trim();
    }
    public String platformNames(){//platform listindeki tüm platformları bir string olarak döndürür.
        String result = "";
        for ( int i =0;i<platform.size();i++){
            result += platform.get(i) +" ";
        }
        return result.trim();
    }
}

