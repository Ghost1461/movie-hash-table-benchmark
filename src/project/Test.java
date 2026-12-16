package project;

import java.io.*;
import java.util.*;

public class Test {
    static String searchFilePath = "data/sample_search.txt";

    public static void main(String[] args) {
        String csvFilePath = args.length > 0 ? args[0] : "data/sample_movies.csv";
        if (args.length > 1) searchFilePath = args[1];
        String strategy = args.length > 2 ? args[2].toUpperCase(Locale.ROOT) : "SSF_LP";
        Scanner scanner = new Scanner(System.in);
        System.out.println("Write a load factor like 0.8 or 0.5");
        if (!scanner.hasNextDouble()) {
            System.err.println("Expected a numeric load factor.");
            return;
        }
        double loadfactor = scanner.nextDouble();
        if (!(loadfactor > 0 && loadfactor < 1)) {
            System.err.println("Load factor must be between 0 and 1 (exclusive).");
            return;
        }
        DictionaryInterface<String, Movie> table;
        switch (strategy) {
            case "SSF_LP": table = new HashedDictionarySSF_LP<>(loadfactor); break;
            case "SSF_DH": table = new HashedDictionarySSF_DH<>(loadfactor); break;
            case "PAF_LP": table = new HashedDictionaryPAF_LP<>(loadfactor); break;
            case "PAF_DH": table = new HashedDictionaryPAF_DH<>(loadfactor); break;
            default: System.err.println("Unknown strategy: " + strategy); return;
        }
        if (!new File(csvFilePath).isFile()) {
            System.err.println("Dataset not found: " + csvFilePath);
            return;
        }
        readCSV(csvFilePath, table);
        menu(table, scanner);
    }

    public static DictionaryInterface<String, Movie> readCSV(String filePath, DictionaryInterface<String, Movie> table) {
        String line;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine();

// Film datalarını bölmeye başlıyoruz.
            while ((line = br.readLine()) != null) {
                String url = null;
                String title = null;
                String type = null;
                String genres = "";
                String releaseYear = null;
                String imdbId = null;
                String imdbAverageRating = null;
                String imdbNumVotes = null;
                List<String> platform = new ArrayList<>();
                Map<String,List<String>> platformLanguageOptions = new HashMap<>();


                line = line.replace("\"", "");


                String[] parts = line.split(",", 2);
                url = parts[0].trim();
                line = parts[1].trim();

                // split by tv or movie
                int indexTv = line.indexOf("tv");
                int indexMovie = line.indexOf("movie");
                if (indexTv != -1) {
                    title = line.substring(0, indexTv - 1).trim();
                    type = line.substring(indexTv, indexTv + 2);
                    line = line.substring(indexTv + 3).trim(); // Skip ","
                } else if (indexMovie != -1) {
                    title = line.substring(0, indexMovie - 1).trim();
                    type = line.substring(indexMovie, indexMovie + 5);
                    line = line.substring(indexMovie + 6).trim(); // Skip ","
                }

                String[] pr = line.split(",", 2);

                if(pr[0].isEmpty()){
                    genres=" ";
                    line=pr[1];
                }else{
                    boolean foundNumber = false;
                    String[] part = line.split(",");
                    StringBuilder remaining = new StringBuilder();
                    StringBuilder genreBuilder = new StringBuilder();

                    for (String p : part) {
                        p = p.trim();


                        if (!foundNumber && (p.isEmpty()|| Character.isDigit(p.charAt(0)) )) {
                            foundNumber = true;
                        }

                        if (foundNumber) {
                            remaining.append(p).append(", ");
                        } else {
                            genreBuilder.append(p).append(", ");
                        }
                    }


                    if (!genreBuilder.isEmpty()) genres = genreBuilder.substring(0, genreBuilder.length() - 2);
                    if (!remaining.isEmpty()) line = remaining.substring(0, remaining.length() - 2);
                }



                String[] prt = line.split(",");


                if (!prt[0].trim().isEmpty()) {
                    releaseYear = prt[0].trim();
                } else {
                    releaseYear = " ";
                }


                if (!prt[1].trim().isEmpty()) {
                    imdbId = prt[1].trim();
                } else {
                    imdbId = " ";
                }



                if (!prt[2].trim().isEmpty()) {
                    imdbAverageRating = prt[2].trim();
                } else {
                    imdbAverageRating = " ";
                }



                if (!prt[3].trim().isEmpty()) {
                    imdbNumVotes = prt[3].trim();
                } else {
                    imdbNumVotes = " ";
                }



                platform.add(prt[4].trim());
                String platformName=prt[4];

                for (int i = 5; i < prt.length; i += 2) {

                    String language=prt[i];

                    platformLanguageOptions.putIfAbsent(platformName, new ArrayList<>());
                    platformLanguageOptions.get(platformName).add(language);

                }

                // Movie nesnesine oluşturma.
                Movie movie = new Movie(url, title, type, genres, releaseYear, imdbAverageRating,
                        imdbNumVotes );


                movie.addPlatform(platformName);

                for (Map.Entry<String, List<String>> entry : platformLanguageOptions.entrySet()) {
                    platformName = entry.getKey();
                    for (String language : entry.getValue()) {
                        movie.addPlatformDil(platformName, language);
                    }
                }

                // filmi hash tablosuna ekleme.
                table.add(imdbId, movie);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return table;
    }
    static void menu(DictionaryInterface<String, Movie> table, Scanner scanner) {//Menu metodu

        int choice;
        do {
            System.out.println( );
            System.out.println("-----------------------------------------");
            System.out.println("Main Menu:");
            System.out.println("1. Load dataset");
            System.out.println("2. Run 1000 search test");
            System.out.println("3. Search for a media item with the ImdbId.");
            System.out.println("4. List the top 10 media according to user votes");
            System.out.println("5. List all the media streams in a given country");
            System.out.println("6. List the media items that are streaming on all 5 platforms");
            System.out.println("7. Exit");
            System.out.print("Choose please (1/2/3/4/5/6/7): ");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:

                    System.out.println("Dataset loaded.");
                    table.displayMetrics();
                    break;
                case 2:
                    System.out.println("Running 1000 search test...");

                    runSearchTest(table);

                    break;
                case 3:
                    System.out.println("Please, type an IMDb ID:");
                    String imdbId = scanner.nextLine();
                    searchByImdbId(table, imdbId);
                    break;
                case 4:
                    listTop10MediaByVotes(table);
                    break;
                case 5:
                    System.out.println("Please, type a country name code:");
                    String countryCode = scanner.nextLine().toUpperCase();
                    listMediaByCountry(table,countryCode);
                    break;
                case 6:
                    listMediaOnAllPlatforms(table);
                    break;
                case 7:
                    System.out.println("Exiting program...");
                    break;
                default:
                    System.out.println("Invalid choice, please try again!");
            }


        } while (choice != 7);

        scanner.close();
    }
    private static void runSearchTest(DictionaryInterface<String, Movie> table) {//Bir dosyadan 1000 IMDb ID'sini okur ve her birinin hash tablosunda olup olmadığını kontrol eder.
        List<String> imdbIds = readImdbIdsFromFile(searchFilePath);

        if (imdbIds.size() < 1000) {
            System.out.println("The file contains less than 1000 IMDb IDs.");
            return;
        }

        long startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            String imdbId = imdbIds.get(i);
            table.contains(imdbId);
            table.getValue(imdbId);

        }
        long endTime = System.nanoTime();    // End time
        long duration = (endTime - startTime); // Calculate time taken
         System.out.println("Time taken for 1000 searches: " + duration + " nanoseconds");


    }
    private static List<String> readImdbIdsFromFile(String filePath) {//Bir dosyadan IMDb ID'lerini okur ve bir listeye ekler.
        List<String> imdbIds = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                imdbIds.add(line.trim());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return imdbIds;
    }
    private static void searchByImdbId(DictionaryInterface<String, Movie> table, String imdbId) {//Kullanıcının girdiği bir IMDb ID'siyle film araması yapar ve film bilgilerini ekrana yazar.

        if (table.contains(imdbId)) {

            System.out.println("Movie found: " + table.getValue(imdbId).display());

        } else {
            System.out.println("Movie not found with IMDb ID: " + imdbId);
        }
    }
    private static void listTop10MediaByVotes(DictionaryInterface<String, Movie> table) {//IMDb oylamalarına göre en çok oylanan 10 filmi bulur ve sıralar.
        Movie[] top10Movies = new Movie[10];
        int[] top10Votes = new int[10];

        for (int i = 0; i < 10; i++) {
            top10Votes[i] = 0;
            top10Movies[i] = null;
        }

        Iterator<Movie> iterator = table.getValueIterator();
        while (iterator.hasNext()) {
            Movie movie = iterator.next();
            try {
                int movieVotes = Integer.parseInt(movie.getImdbNumVotes().trim());

                for (int i = 0; i < 10; i++) {
                    if (movieVotes > top10Votes[i]) {
                        for (int j = 9; j > i; j--) {
                            top10Votes[j] = top10Votes[j - 1];
                            top10Movies[j] = top10Movies[j - 1];
                        }
                        top10Votes[i] = movieVotes;
                        top10Movies[i] = movie;
                        break;
                    }
                }
            } catch (NumberFormatException | NullPointerException e) {
                // Handle movies with invalid or missing votes
              //  System.out.println("Skipping movie due to invalid votes: " + movie.getTitle());
            }
        }

        System.out.println("Top 10 Media by Votes:");
        System.out.println();
        for (int i = 0; i < 10; i++) {
            if (top10Movies[i] != null) {
                System.out.println((i + 1) + ". " + top10Movies[i].getTitle() +
                        " with \n" + top10Movies[i].getImdbNumVotes() + " votes.");
                System.out.println();
            }
        }
    }
    public static void listMediaByCountry(DictionaryInterface<String, Movie> table, String countryCode) {//Belirli bir ülke kodunda bulunan filmleri ve bu filmlerin yayınlandığı platformları listeler.
        Iterator<Movie> movieIterator = table.getValueIterator();
        Iterator<String> keyIterator = table.getKeyIterator();


        System.out.println("Listing media streams available in country: " + countryCode);
        System.out.println("Title | Platform(s) | IMDb ID");


        while (movieIterator.hasNext()) {
            Movie movie = movieIterator.next();
            String movie1= keyIterator.next();
            Map<String, List<String>> platformDilSeçenekleri = movie.getPlatformDilSeçenekleri();


            for (Map.Entry<String, List<String>> platformEntry : platformDilSeçenekleri.entrySet()) {
                String platform = platformEntry.getKey();
                List<String> languages = platformEntry.getValue();

                for (String language : languages) {
                    if (language.contains(countryCode)) {

                        System.out.println(movie.getTitle() + " | " + platform + " | " + movie1.substring(0));
                        break;
                    }
                }
            }
        }
    }
    public static void listMediaOnAllPlatforms(DictionaryInterface<String, Movie> table) {//Beş ana platformda (Netflix, Amazon, Apple TV+, Hulu, HBO Max) mevcut olan filmleri listeler.
        Iterator<Movie> iterator = table.getValueIterator();


        System.out.println("Media items available on all 5 platforms:");

        while (iterator.hasNext()) {
            Movie movie = iterator.next();
            if(movie.getPlatformLength()==5){
                System.out.println(movie.getTitle());
            }
        }
    }
}
