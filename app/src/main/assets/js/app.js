"use strict";

/* =====================================
   MOZA PLAYER - APPLICATION JAVASCRIPT
   Interface et gestion de la bibliothèque
===================================== */

const MoZaPlayer = (() => {
    const state = {
        currentPage: "home",
        media: [],
        playlists: [],
        favorites: [],
        search: ""
    };

    const pageElements = {
        home: "homePage",
        music: "musicPage",
        videos: "videosPage",
        playlists: "playlistsPage",
        favorites: "favoritesPage"
    };

    const elements = {
        search: document.getElementById("searchInput"),
        musicList: document.getElementById("musicList"),
        videoList: document.getElementById("videoList"),
        recentMedia: document.getElementById("recentMedia"),
        playlistList: document.getElementById("playlistList"),
        favoritesList: document.getElementById("favoritesList"),
        musicCount: document.getElementById("musicCount"),
        videoCount: document.getElementById("videoCount"),
        settingsBtn: document.getElementById("settingsBtn"),
        createPlaylistBtn: document.getElementById("createPlaylistBtn")
    };

    function escapeHTML(value) {
        return String(value ?? "").replace(/[&<>"']/g, character => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        })[character]);
    }

    function showPage(page) {
        if (!pageElements[page]) return;

        state.currentPage = page;

        document.querySelectorAll(".page").forEach(element => {
            element.classList.remove("active");
        });

        document.getElementById(pageElements[page])?.classList.add("active");

        document.querySelectorAll("[data-page]").forEach(button => {
            button.classList.toggle(
                "active",
                button.dataset.page === page
            );
        });

        window.scrollTo({ top: 0, behavior: "smooth" });
        renderCurrentPage();
    }

    function getFilteredMedia(type) {
        return state.media.filter(item => {
            const matchesType = item.type === type;

            const text = `${item.title || ""} ${item.artist || ""}`
                .toLowerCase();

            const matchesSearch = text.includes(state.search);

            return matchesType && matchesSearch;
        });
    }

    function createMediaCard(item) {
        const title = escapeHTML(item.title || "Sans titre");
        const artist = escapeHTML(item.artist || "Fichier local");
        const icon = item.type === "video" ? "▶" : "♫";
        const id = escapeHTML(item.id || "");

        return `
            <article class="media-item">
                <div class="media-cover">${icon}</div>

                <div class="media-info">
                    <strong>${title}</strong>
                    <small>${artist}</small>
                </div>

                <button
                    class="media-action"
                    data-play-id="${id}"
                    aria-label="Lire ${title}">
                    ▶
                </button>
            </article>
        `;
    }

    function renderList(container, items, emptyMessage) {
        if (!container) return;

        if (!items.length) {
            container.innerHTML = `
                <p class="empty-message">
                    ${escapeHTML(emptyMessage)}
                </p>
            `;
            return;
        }

        container.innerHTML = items
            .map(createMediaCard)
            .join("");
    }

    function renderCounts() {
        const musicCount = state.media.filter(
            item => item.type === "audio"
        ).length;

        const videoCount = state.media.filter(
            item => item.type === "video"
        ).length;

        if (elements.musicCount) {
            elements.musicCount.textContent =
                `${musicCount} chanson${musicCount !== 1 ? "s" : ""}`;
        }

        if (elements.videoCount) {
            elements.videoCount.textContent =
                `${videoCount} vidéo${videoCount !== 1 ? "s" : ""}`;
        }
    }

    function renderHome() {
        const recent = [...state.media].slice(-5).reverse();

        renderList(
            elements.recentMedia,
            recent.filter(item => {
                const text = `${item.title || ""} ${item.artist || ""}`
                    .toLowerCase();
                return text.includes(state.search);
            }),
            "Aucun fichier trouvé. Autorisez l'accès à vos médias."
        );
    }

    function renderMusic() {
        renderList(
            elements.musicList,
            getFilteredMedia("audio"),
            "Aucune musique trouvée."
        );
    }

    function renderVideos() {
        renderList(
            elements.videoList,
            getFilteredMedia("video"),
            "Aucune vidéo trouvée."
        );
    }

    function renderPlaylists() {
        if (!elements.playlistList) return;

        if (!state.playlists.length) {
            elements.playlistList.innerHTML = `
                <p class="empty-message">
                    Aucune playlist pour le moment.
                </p>
            `;
            return;
        }

        elements.playlistList.innerHTML = state.playlists
            .map(playlist => `
                <article class="media-item">
                    <div class="media-cover">▤</div>
                    <div class="media-info">
                        <strong>${escapeHTML(playlist.name)}</strong>
                        <small>${playlist.items.length} élément(s)</small>
                    </div>
                </article>
            `)
            .join("");
    }

    function renderFavorites() {
        const favoriteItems = state.media.filter(item =>
            state.favorites.includes(String(item.id))
        );

        renderList(
            elements.favoritesList,
            favoriteItems,
            "Vous n'avez pas encore de favoris."
        );
    }

    function renderCurrentPage() {
        renderCounts();

        switch (state.currentPage) {
            case "home":
                renderHome();
                break;
            case "music":
                renderMusic();
                break;
            case "videos":
                renderVideos();
                break;
            case "playlists":
                renderPlaylists();
                break;
            case "favorites":
                renderFavorites();
                break;
        }
    }

    function addMedia(mediaItems) {
        if (!Array.isArray(mediaItems)) return;

        state.media = mediaItems
            .filter(item =>
                item &&
                (item.type === "audio" || item.type === "video")
            )
            .map((item, index) => ({
                id: String(item.id ?? index),
                title: String(item.title ?? "Sans titre"),
                artist: String(item.artist ?? "Fichier local"),
                type: item.type
            }));

        renderCurrentPage();
    }

    function createPlaylist() {
        const name = window.prompt("Nom de votre playlist :");

        if (!name || !name.trim()) return;

        state.playlists.push({
            id: Date.now().toString(),
            name: name.trim(),
            items: []
        });

        renderPlaylists();
    }

    function handleMediaClick(event) {
        const button = event.target.closest("[data-play-id]");
        if (!button) return;

        const mediaId = button.dataset.playId;

        /*
         * La lecture sera connectée à Android
         * lorsque le pont Kotlin sera intégré.
         */
        if (
            window.MoZaAndroid &&
            typeof window.MoZaAndroid.playMedia === "function"
        ) {
            window.MoZaAndroid.playMedia(mediaId);
        } else {
            window.alert(
                "La lecture sera activée après la connexion du lecteur Android."
            );
        }
    }

    function initialize() {
        document.querySelectorAll("[data-page]").forEach(button => {
            button.addEventListener("click", () => {
                showPage(button.dataset.page);
            });
        });

        elements.search?.addEventListener("input", event => {
            state.search = event.target.value.trim().toLowerCase();
            renderCurrentPage();
        });

        elements.createPlaylistBtn?.addEventListener(
            "click",
            createPlaylist
        );

        document.addEventListener("click", handleMediaClick);

        elements.settingsBtn?.addEventListener("click", () => {
            window.alert("Les paramètres seront disponibles prochainement.");
        });

        renderCurrentPage();
    }

    return {
        initialize,
        showPage,
        addMedia
    };
})();

document.addEventListener("DOMContentLoaded", () => {
    MoZaPlayer.initialize();
});

/*
 * Fonction prévue pour recevoir les médias
 * depuis Android après l'intégration Kotlin.
 */
window.MoZaPlayer = MoZaPlayer;
