package info.dourok.voicebot.media

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Danh sách phát cá nhân lưu ngay trên loa (filesDir/playlists.json) nên mất điện hay
 * khởi động lại vẫn còn. Mỗi danh sách: {id, name, tracks:[{video_id,title,artist,thumbnail,duration}]}.
 * Học ý tưởng từ R1BOX, viết lại theo cách của R1 của Lực.
 */
object Playlists {
    private fun file(dir: File) = File(dir, "playlists.json")

    @Synchronized
    fun load(dir: File): JSONArray = try {
        val f = file(dir)
        if (f.exists()) JSONArray(f.readText()) else JSONArray()
    } catch (e: Exception) {
        JSONArray()
    }

    @Synchronized
    private fun save(dir: File, list: JSONArray) {
        val tmp = File(dir, "playlists.json.tmp")
        tmp.writeText(list.toString())
        tmp.renameTo(file(dir))
    }

    fun stateJson(dir: File): String =
        JSONObject().put("ok", true).put("playlists", load(dir)).toString()

    @Synchronized
    fun create(dir: File, name: String): String {
        val clean = name.trim().take(60)
        if (clean.isEmpty()) return err("Bạn đặt tên danh sách trước nhé")
        val list = load(dir)
        for (i in 0 until list.length()) {
            if (list.optJSONObject(i)?.optString("name").equals(clean, true)) {
                return err("Đã có danh sách tên này rồi")
            }
        }
        list.put(
            JSONObject()
                .put("id", System.currentTimeMillis().toString())
                .put("name", clean)
                .put("tracks", JSONArray())
        )
        save(dir, list)
        return stateJson(dir)
    }

    @Synchronized
    fun delete(dir: File, id: String): String {
        val list = load(dir)
        val out = JSONArray()
        for (i in 0 until list.length()) {
            val p = list.optJSONObject(i) ?: continue
            if (p.optString("id") != id) out.put(p)
        }
        save(dir, out)
        return stateJson(dir)
    }

    @Synchronized
    fun rename(dir: File, id: String, name: String): String {
        val clean = name.trim().take(60)
        if (clean.isEmpty()) return err("Tên mới đang trống")
        val list = load(dir)
        find(list, id)?.put("name", clean) ?: return err("Không thấy danh sách này")
        save(dir, list)
        return stateJson(dir)
    }

    /** Thêm một bài; bài đã có trong danh sách thì không thêm trùng. */
    @Synchronized
    fun addTrack(dir: File, id: String, track: JSONObject): String {
        val list = load(dir)
        val p = find(list, id) ?: return err("Không thấy danh sách này")
        val vid = track.optString("video_id", "")
        if (vid.isEmpty()) return err("Bài này thiếu mã để phát")
        val tracks = p.optJSONArray("tracks") ?: JSONArray().also { p.put("tracks", it) }
        for (i in 0 until tracks.length()) {
            if (tracks.optJSONObject(i)?.optString("video_id") == vid) {
                return JSONObject().put("ok", true).put("duplicate", true)
                    .put("playlists", list).toString()
            }
        }
        tracks.put(
            JSONObject()
                .put("video_id", vid)
                .put("title", track.optString("title", ""))
                .put("artist", track.optString("artist", ""))
                .put("thumbnail", track.optString("thumbnail", ""))
                .put("duration", track.optString("duration", ""))
        )
        save(dir, list)
        return stateJson(dir)
    }

    @Synchronized
    fun removeTrack(dir: File, id: String, index: Int): String {
        val list = load(dir)
        val p = find(list, id) ?: return err("Không thấy danh sách này")
        val tracks = p.optJSONArray("tracks") ?: return stateJson(dir)
        if (index in 0 until tracks.length()) tracks.remove(index)
        save(dir, list)
        return stateJson(dir)
    }

    fun tracksOf(dir: File, id: String): JSONArray? =
        find(load(dir), id)?.optJSONArray("tracks")

    private fun find(list: JSONArray, id: String): JSONObject? {
        for (i in 0 until list.length()) {
            val p = list.optJSONObject(i) ?: continue
            if (p.optString("id") == id) return p
        }
        return null
    }

    private fun err(msg: String): String =
        JSONObject().put("ok", false).put("error", msg).toString()
}
