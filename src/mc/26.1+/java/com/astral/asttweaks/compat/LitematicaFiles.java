package com.astral.asttweaks.compat;

import fi.dy.masa.litematica.util.FileType;
import java.io.File;
import java.nio.file.Path;

/**
 * Litematica のファイル API に渡す型の差を吸収する。Litematica は 0.2x（1.21 以降）で File から Path に変わった。
 */
final class LitematicaFiles {
    private LitematicaFiles() {}

    static FileType fileType(File file) {
        return FileType.fromFile(file.toPath());
    }

    /** スキマティックを読み込む API に渡す、ファイルの置かれたディレクトリ */
    static Path schematicDir(File file) {
        return file.getParentFile().toPath();
    }
}
