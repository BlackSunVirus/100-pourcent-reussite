// Formulaire « Nouvel article » : éditeur de texte riche, tags/catégories, couverture, pièces jointes.
(function () {
    const form = document.getElementById('form-article');
    if (!form) return;

    // Mêmes limites que application.properties / ArticleService
    const MO = 1024 * 1024;
    const MAX_PHOTO = 5 * MO, MAX_PIECE = 20 * MO, MAX_IMAGE_TEXTE = 2 * MO, MAX_TOTAL = 55 * MO;

    /* ---------- Éditeur de texte (type Google Doc) ---------- */
    const editeur = document.getElementById('editeur');
    const champContenu = document.getElementById('description');
    const nbMots = document.getElementById('nb-mots');
    const lecture = document.getElementById('lecture');

    function majCompteurMots() {
        const texte = editeur.innerText.trim();
        const mots = texte ? texte.split(/\s+/).length : 0;
        nbMots.textContent = mots;
        lecture.textContent = Math.max(1, Math.round(mots / 200));
    }

    document.querySelectorAll('.editor__bar .tool').forEach(function (bouton) {
        // mousedown + preventDefault : la sélection reste dans l'éditeur
        bouton.addEventListener('mousedown', function (e) {
            e.preventDefault();
        });
        bouton.addEventListener('click', function () {
            editeur.focus();
            const action = bouton.dataset.action;
            if (action === 'lien') {
                const url = window.prompt('Adresse du lien (https://…)');
                if (url) document.execCommand('createLink', false, url);
            } else if (action === 'image') {
                document.getElementById('image-editeur').click();
            } else {
                document.execCommand(bouton.dataset.cmd, false, bouton.dataset.val || null);
            }
            majCompteurMots();
        });
    });

    // Image dans le texte : insérée en base64 (simple pour le TP ; en prod, l'envoyer au serveur et insérer son URL)
    document.getElementById('image-editeur').addEventListener('change', function () {
        const fichier = this.files[0];
        if (!fichier) return;
        if (fichier.size > MAX_IMAGE_TEXTE) {
            window.alert('Image trop lourde pour le texte (2 Mo max). Utilise plutôt la photo de couverture ou une pièce jointe.');
            this.value = '';
            return;
        }
        const lecteur = new FileReader();
        lecteur.onload = function () {
            editeur.focus();
            document.execCommand('insertImage', false, lecteur.result);
        };
        lecteur.readAsDataURL(fichier);
        this.value = '';
    });

    editeur.addEventListener('input', majCompteurMots);
    majCompteurMots();

    /* ---------- Compteur de la description ---------- */
    const description = document.getElementById('descriptionCourte');
    const compteurDesc = document.getElementById('compteur-description');
    description.addEventListener('input', function () {
        compteurDesc.textContent = description.value.length;
    });

    /* ---------- Tags : saisie avec suggestions et un champ caché par tag ---------- */
    const saisie = document.getElementById('saisie-tag');
    const listeTags = document.getElementById('liste-tags');
    const suggestions = document.getElementById('suggestions-tags');
    const categories = Array.isArray(window.CATEGORIES) ? window.CATEGORIES : [];
    const tagsChoisis = () => Array.from(listeTags.querySelectorAll('input[name="tags"]'))
        .map((champ) => champ.value);

    function majResume() {
        const resume = document.getElementById('resume-categories');
        if (resume) resume.textContent = tagsChoisis().join(', ') || 'aucune catégorie';
    }

    function ajouterTag(valeur) {
        const texte = valeur.trim().replace(/\s+/g, ' ');
        if (!texte || tagsChoisis().some((tag) => tag.toLowerCase() === texte.toLowerCase())) return;
        const ligne = document.createElement('li');
        ligne.className = 'chip';
        const libelle = document.createElement('span');
        libelle.textContent = texte;
        const champ = document.createElement('input');
        champ.type = 'hidden';
        champ.name = 'tags';
        champ.value = texte;
        const retirer = document.createElement('button');
        retirer.type = 'button';
        retirer.setAttribute('aria-label', 'Retirer le tag ' + texte);
        retirer.textContent = '×';
        ligne.append(libelle, champ, retirer);
        listeTags.appendChild(ligne);
        majResume();
    }

    listeTags.addEventListener('click', function (e) {
        const bouton = e.target.closest('button');
        if (bouton) {
            bouton.closest('li').remove();
            majResume();
        }
    });

    function afficherSuggestions() {
        const recherche = saisie.value.trim().toLowerCase();
        suggestions.replaceChildren();
        const dejaChoisis = tagsChoisis().map((tag) => tag.toLowerCase());
        const candidates = categories.filter((tag) => tag.toLowerCase().includes(recherche)
            && !dejaChoisis.includes(tag.toLowerCase())).slice(0, 6);
        candidates.forEach(function (tag) {
            const ligne = document.createElement('li');
            const bouton = document.createElement('button');
            bouton.type = 'button';
            bouton.setAttribute('role', 'option');
            bouton.textContent = tag;
            ligne.appendChild(bouton);
            suggestions.appendChild(ligne);
        });
        suggestions.hidden = candidates.length === 0;
        saisie.setAttribute('aria-expanded', String(!suggestions.hidden));
    }

    saisie.addEventListener('input', afficherSuggestions);
    saisie.addEventListener('keydown', function (e) {
        if (e.key === 'Enter' && saisie.value.trim()) {
            e.preventDefault();
            const texte = saisie.value.trim();
            const exacte = categories.find((tag) => tag.toLowerCase() === texte.toLowerCase());
            ajouterTag(exacte || texte);
            saisie.value = '';
            afficherSuggestions();
        } else if (e.key === 'Escape') {
            suggestions.hidden = true;
            saisie.setAttribute('aria-expanded', 'false');
        }
    });
    suggestions.addEventListener('click', function (e) {
        const bouton = e.target.closest('button');
        if (!bouton) return;
        ajouterTag(bouton.textContent);
        saisie.value = '';
        suggestions.hidden = true;
        saisie.setAttribute('aria-expanded', 'false');
        saisie.focus();
    });
    majResume();

    /* ---------- Photo de couverture ---------- */
    const inputCouv = document.getElementById('couverture');
    const apercu = document.getElementById('apercu-couverture');
    const zone = document.getElementById('zone-couverture');
    const imgCouv = document.getElementById('img-couverture');
    const nomCouv = document.getElementById('nom-couverture');
    const supprimerCouv = document.getElementById('supprimer-couverture');

    inputCouv.addEventListener('change', function () {
        const f = inputCouv.files[0];
        if (!f) return;
        if (f.size > MAX_PHOTO) {
            window.alert('« ' + f.name + ' » est trop lourde : 5 Mo max pour la photo de couverture.');
            inputCouv.value = '';
            return;
        }
        imgCouv.src = URL.createObjectURL(f);
        nomCouv.textContent = f.name;
        apercu.hidden = false;
        zone.hidden = true;
        supprimerCouv.value = 'false';
    });
    document.getElementById('retirer-couverture').addEventListener('click', function () {
        inputCouv.value = '';
        imgCouv.removeAttribute('src');
        apercu.hidden = true;
        zone.hidden = false;
        supprimerCouv.value = 'true';
    });
    // Glisser-déposer sur la zone
    ['dragover', 'dragenter'].forEach((ev) => zone.addEventListener(ev, function (e) {
        e.preventDefault();
        zone.classList.add('is-over');
    }));
    ['dragleave', 'drop'].forEach((ev) => zone.addEventListener(ev, function () {
        zone.classList.remove('is-over');
    }));
    zone.addEventListener('drop', function (e) {
        e.preventDefault();
        if (e.dataTransfer.files.length) {
            inputCouv.files = e.dataTransfer.files;
            inputCouv.dispatchEvent(new Event('change'));
        }
    });

    /* ---------- Pièces jointes ---------- */
    const inputPieces = document.getElementById('pieces');
    const listePieces = document.getElementById('liste-pieces');
    const taille = (o) => o >= 1048576 ? (o / 1048576).toFixed(1).replace('.', ',') + ' Mo' : Math.max(1, Math.round(o / 1024)) + ' Ko';
    let nouveauxFichiers = []; // cumule les fichiers choisis en plusieurs fois

    // Pièces déjà enregistrées : on retire la ligne et on signale l'id au serveur
    listePieces.querySelectorAll('.file__del[data-id]').forEach(function (bouton) {
        bouton.addEventListener('click', function () {
            const cache = document.createElement('input');
            cache.type = 'hidden';
            cache.name = 'piecesASupprimer';
            cache.value = bouton.dataset.id;
            form.appendChild(cache);
            bouton.closest('.file').remove();
        });
    });

    // Recopie la liste dans le champ fichier pour que seuls les fichiers gardés soient envoyés
    function majInputPieces() {
        const dt = new DataTransfer();
        nouveauxFichiers.forEach((f) => dt.items.add(f));
        inputPieces.files = dt.files;
    }

    function afficherNouveaux() {
        listePieces.querySelectorAll('.file--new').forEach((li) => li.remove());
        nouveauxFichiers.forEach(function (f, i) {
            const li = document.createElement('li');
            li.className = 'file file--new';
            const ext = document.createElement('span');
            ext.className = 'file__ext';
            ext.textContent = (f.name.includes('.') ? f.name.split('.').pop() : 'FIC').slice(0, 4).toUpperCase();
            const nom = document.createElement('span');
            nom.className = 'file__name';
            const strong = document.createElement('strong');
            strong.textContent = f.name;
            const small = document.createElement('small');
            small.textContent = taille(f.size) + ' · nouveau';
            nom.append(strong, small);
            const suppr = document.createElement('button');
            suppr.type = 'button';
            suppr.className = 'file__del';
            suppr.title = 'Supprimer';
            suppr.setAttribute('aria-label', 'Supprimer ' + f.name);
            suppr.textContent = '×';
            suppr.addEventListener('click', function () {
                nouveauxFichiers.splice(i, 1);
                majInputPieces();
                afficherNouveaux();
            });
            li.append(ext, nom, suppr);
            listePieces.appendChild(li);
        });
    }

    inputPieces.addEventListener('change', function () {
        Array.from(inputPieces.files).forEach(function (f) {
            if (f.size > MAX_PIECE) {
                window.alert('« ' + f.name + ' » est trop lourd : 20 Mo max par pièce jointe.');
                return;
            }
            const doublon = nouveauxFichiers.some((x) => x.name === f.name && x.size === f.size);
            if (!doublon) nouveauxFichiers.push(f);
        });
        majInputPieces();
        afficherNouveaux();
    });

    /* ---------- Envoi : recopier l'éditeur dans le champ caché ---------- */
    form.addEventListener('submit', function (e) {
        // Un tag tapé sans appuyer sur Entrée est quand même ajouté
        if (saisie.value.trim()) {
            const texte = saisie.value.trim();
            const exacte = categories.find((c) => c.toLowerCase() === texte.toLowerCase());
            ajouterTag(exacte || texte);
            saisie.value = '';
        }
        champContenu.value = editeur.innerHTML.trim();
        const total = nouveauxFichiers.reduce((t, f) => t + f.size, 0)
            + (inputCouv.files[0] ? inputCouv.files[0].size : 0) + champContenu.value.length;
        if (total > MAX_TOTAL) {
            e.preventDefault();
            window.alert('L’article et ses fichiers dépassent 55 Mo : retire une pièce jointe.');
            return;
        }
        // Fichier ouvert directement (sans Spring) : pas de serveur, l'envoi rechargerait la page
        // avec les données d'exemple du HTML. On bloque pour ne pas perdre la saisie.
        if (location.protocol === 'file:') {
            e.preventDefault();
            const tags = tagsChoisis();
            window.alert('Aperçu sans serveur : rien n’est enregistré.\nTags envoyés : ' + (tags.length ? tags.join(', ') : 'aucun'));
        }
    });
})();
