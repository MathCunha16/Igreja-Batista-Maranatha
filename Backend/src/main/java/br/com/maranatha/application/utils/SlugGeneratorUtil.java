package br.com.maranatha.application.utils;

import com.github.slugify.Slugify;

public class SlugGeneratorUtil {

    private final Slugify slg = Slugify.builder().build();

    public String generateSlug(String text){
        return slg.slugify(text);
    }
}
