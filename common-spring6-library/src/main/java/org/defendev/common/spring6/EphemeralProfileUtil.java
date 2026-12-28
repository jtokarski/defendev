package org.defendev.common.spring6;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.lang.String.format;
import static java.util.Objects.isNull;



public class EphemeralProfileUtil {

    /**
     *
     * Dedicated for local automation, where unit-tests are used for executing tasks that involve
     * file manipulation and we want to avoid hardcoding target paths.
     *
     * @param relatedFileName the name of a file to act as a stub. File that is commited to repository, and
     *                        is always present on classpath.
     * @param moduleDirectoryName used to identify the module root path
     * @param targetFileRelativePath relative to module root path
     * @return absolute filesystem path to requested target file
     */
    public static Path establishTargetPath(
        String relatedFileName,
        String moduleDirectoryName,
        String targetFileRelativePath
    ) {
        final ClassPathResource relatedResource = new ClassPathResource(relatedFileName);
        try {
            if (relatedResource.isFile()) {
                final Path relatedResourcePath = relatedResource.getFile().toPath();
                Path projectPath = null;
                Path traverse = relatedResourcePath;
                for (int i = 0; i < relatedResourcePath.getNameCount(); i++) {
                    traverse = traverse.getParent();
                    if (moduleDirectoryName.equals(traverse.getFileName().toString())) {
                        projectPath = traverse;
                        break;
                    }
                }
                if (isNull(projectPath)) {
                    throw new RuntimeException(format("Module directory [%s] not found in related resource path [%s]",
                        moduleDirectoryName, relatedResourcePath));
                }
                final Path profileFilePath = projectPath.resolve(targetFileRelativePath);
                final Path profileFileParentDirPath = profileFilePath.getParent();
                if (!Files.exists(profileFileParentDirPath)) {
                    throw new RuntimeException("Profile file parent directory does not exist: " +
                        profileFileParentDirPath);
                }
                if (!Files.exists(profileFilePath)) {
                    Files.createFile(profileFilePath);
                }
                if (!profileFilePath.isAbsolute()) {
                    throw new RuntimeException(format("Established path [%s] is not absolute", profileFilePath));
                }
                return profileFilePath;
            } else {
                throw new RuntimeException(format("Unable to establish target path - not a file: %s",
                    relatedFileName));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
