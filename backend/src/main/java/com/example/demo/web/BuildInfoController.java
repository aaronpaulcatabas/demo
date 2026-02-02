package com.example.demo.web;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.info.GitProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class BuildInfoController {

  private final ObjectProvider<BuildProperties> buildProvider;
  private final ObjectProvider<GitProperties> gitProvider;

  public BuildInfoController(ObjectProvider<BuildProperties> buildProvider,
                             ObjectProvider<GitProperties> gitProvider) {
    this.buildProvider = buildProvider;
    this.gitProvider = gitProvider;
  }

  @GetMapping("/api/build-info")
  public Map<String, Object> buildInfo() {
    Map<String, Object> out = new LinkedHashMap<>();

    BuildProperties build = buildProvider.getIfAvailable();
    GitProperties git = gitProvider.getIfAvailable();

    out.put("appVersion", build != null ? build.getVersion() : "UNKNOWN");
    out.put("name", build != null ? build.getName() : "Demo Backend");
    out.put("buildTime", build != null && build.getTime() != null ? build.getTime().toString() : "UNKNOWN");

    out.put("gitCommit", git != null ? git.get("commit.id") : "UNKNOWN");
    out.put("gitCommitAbbrev", git != null ? git.get("commit.id.abbrev") : "UNKNOWN");
    out.put("gitBranch", git != null ? git.get("branch") : "UNKNOWN");
    out.put("gitCommitTime", git != null ? git.get("commit.time") : "UNKNOWN");

    // Helpful flag for demo clarity
    out.put("gitInfoAvailable", git != null);

    return out;
  }
}