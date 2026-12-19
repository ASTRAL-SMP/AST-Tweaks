package com.astral.asttweaks.compat;

import fi.dy.masa.litematica.util.FileType;
import java.io.File;

/**
 * Litematica のファイル API に渡す型の差を吸収する。この版の Litematica は File を受け取る。
 */
final class LitematicaFiles {
    private LitematicaFiles() {}

    static FileType fileType(File file) {
        return FileType.fromFile(file);
    }

    /** スキマティックを読み込む API に渡す、ファイルの置かれたディレクトリ */
    static File schematicDir(File file) {
        return file.getParentFile();
    }
}
