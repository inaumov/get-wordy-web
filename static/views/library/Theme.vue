<script>
import {formatDateTime} from "@/js/utils.js";
import RenameModal from "@/components/modal/RenameModal.vue";
import WordsheetTable from "@/components/classes/WordsheetTable.vue";
import Search from "@/components/Search.vue";
import DraftWords from "@/views/library/DraftWords.vue";
import DeleteModal from "@/components/modal/DeleteModal.vue";
import ConfirmationModal from "@/components/modal/ConfirmationModal.vue";
import InformationModal from "@/components/modal/InformationModal.vue";
import DataState from "@/components/DataState.vue";
import {useRoute, useRouter} from "vue-router";
import {useAuth} from '@/js/auth-check.js';

import {
  fetchTheme,
  addToTheme,
  updateThemeName,
  removeFromTheme,
  deleteTheme,
  getWords,
  generateTheme,
  getDraft,
  confirmTheme,
  removeCandidateWord
} from "@/js/themes-api.js";

const STATUS_LABELS = {
  NEW: 'New',
  GENERATING: 'Generating',
  DRAFT: 'Draft',
  CONFIRMED: 'Confirmed',
  PROCESSING: 'Processing',
  READY: 'Ready',
  DRAFT_FAILED: 'Draft generation failed',
  POPULATION_FAILED: 'Population failed'
};

export default {
  components: {
    RenameModal,
    DraftWords,
    WordsheetTable,
    DeleteModal,
    ConfirmationModal,
    InformationModal,
    Search,
    DataState
  },

  props: ["themeId"],
  setup() {
    const router = useRouter();
    const route = useRoute();

    return {
      router,
      route,
      ...useAuth()
    };
  },
  data() {
    return {
      theme: {},
      words: [],
      candidateWords: [],
      confirmed: false,
      deleted: false,
      polling: false,
      loadState: 'loading',
      loadErrorTitle: '',
      startingOperation: '',
      statusLabels: STATUS_LABELS
    };
  },

  computed: {
    ids() {
      return this.words.map(word => word.wordId);
    },

    isEmpty() {
      return this.theme.status === "NEW";
    },

    isGenerating() {
      return this.theme.status === "GENERATING";
    },

    isDraft() {
      return this.theme.status === "DRAFT";
    },

    isConfirmed() {
      return this.theme.status === "CONFIRMED";
    },

    isProcessing() {
      return this.theme.status === "PROCESSING";
    },

    isReady() {
      return this.theme.status === "READY";
    },

    isDraftGenerationFailed() {
      return this.theme.status === "DRAFT_FAILED";
    },

    isPopulationFailed() {
      return this.theme.status === "POPULATION_FAILED";
    }
  },

  methods: {

    formatDateTime,

    async initialize() {
      const wordId = Number(this.route.query.addWordId);
      if (Number.isInteger(wordId) && wordId > 0) {
        try {
          const response = await addToTheme(this.themeId, wordId);
          if (!response?.ok) {
            this.showManualAddNotice();
          } else {
            await this.router.replace({
              query: {} // This preserves the current path and removes all query parameters.
            });
          }
        } catch (error) {
          console.error('Failed to add word to theme:', error);
          this.showManualAddNotice();
        }
      }
      const loaded = await this.getData();
      if (loaded) {
        this.resumeThemePolling();
      }
    },

    showManualAddNotice() {
      this.$refs.informationModal.open({
        title: 'Word was not added to this theme',
        message: 'The word explanation was created, but it could not be attached to this theme. You can add a word manually using Search.'
      });
    },

    async getData() {
      this.loadState = 'loading';
      try {
        const response = await fetchTheme(this.themeId);
        if (!response.ok) {
          this.loadState = 'error';
          this.loadErrorTitle = 'Theme details could not be loaded';
          return false;
        }
        this.theme = await response.json();
      } catch (error) {
        this.loadState = 'error';
        this.loadErrorTitle = 'Theme details could not be loaded';
        console.error('Failed to load theme details:', error);
        return false;
      }

      this.loadErrorTitle = '';

      if (this.theme.status === "READY") {
        try {
          const wordsResponse = await getWords(this.themeId);
          if (wordsResponse.ok) {
            this.words = await wordsResponse.json();
          } else {
            this.loadErrorTitle = 'Theme vocabulary words could not be loaded';
          }
        } catch (error) {
          this.loadErrorTitle = 'Theme vocabulary words could not be loaded';
        }
      } else if (this.theme.status === "DRAFT") {
        try {
          const draftResponse = await getDraft(this.themeId);
          if (draftResponse.ok) {
            this.candidateWords = await draftResponse.json();
          } else {
            this.loadErrorTitle = 'Theme candidate words could not be loaded';
          }
        } catch (error) {
          this.loadErrorTitle = 'Theme candidate words could not be loaded';
        }
      }
      this.loadState = this.loadErrorTitle ? 'partial' : 'loaded';
      return true;
    },

    async generateThemeAction(candidatesLimit) {
      this.startingOperation = 'generation';

      try {
        const response = await generateTheme(this.themeId, candidatesLimit);
        if (response.ok) {
          this.theme.status = "GENERATING";
          await this.pollThemeStatus(["DRAFT", "DRAFT_FAILED"]);
        } else {
          alert("Unable to generate candidates");
        }
      } catch (error) {
        console.error('Unable to generate candidates:', error);
        alert('Unable to generate candidates');
      } finally {
        this.startingOperation = '';
      }
    },

    async retryDraftGeneration() {
      await this.generateThemeAction(undefined)
    },

    async confirmDraftAction() {
      this.startingOperation = 'population';

      try {
        const response = await confirmTheme(this.themeId);

        if (response.ok) {
          this.confirmed = true;
          this.theme.status = "CONFIRMED";
          await this.pollThemeStatus(["READY", "POPULATION_FAILED"]);
        } else {
          alert("Unable to start vocabulary preparation");
        }
      } catch (error) {
        console.error('Unable to start vocabulary preparation:', error);
        alert('Unable to start vocabulary preparation');
      } finally {
        this.startingOperation = '';
      }
    },

    async retryPopulation() {
      await this.confirmDraftAction();
    },

    openRenameModal() {
      this.$refs.renameModal.open();
    },
    openDeleteModal() {
      this.$refs.deleteModal.open();
    },

    async renameTheme(newName) {
      let response = await updateThemeName(this.themeId, newName);
      if (response.ok) {
        this.name = newName; // update model
        console.log('Name has been changed to:', newName, ', for theme id =', this.themeId);
        // todo success notification
      } else {
        alert('Failed')
        // todo failure notification
      }
    },

    async handleAddToTheme(wordExplanation) {
      if (this.themeContains(wordExplanation)) {
        alert("This word already exists");
        return;
      }

      const response = await addToTheme(this.themeId, wordExplanation.wordId);
      if (response.ok) {
        const added = await response.json();
        this.words.push(added);
      } else {
        alert("Error");
      }
    },

    removeWordAction(word) {
      this.$refs.confirmationModal.open({
        title: 'Remove theme word?',
        message: `Remove “${word.lemma}” from this theme?`,
        confirmLabel: 'Remove word',
        pendingLabel: 'Removing…',
        onConfirm: () => this.removeThemeWord(word.wordId)
      });
    },
    async removeThemeWord(wordId) {
      const response = await removeFromTheme(this.themeId, wordId);
      if (response.ok) {
        this.words = this.words.filter(w => w.wordId !== wordId);
        return;
      }
      throw new Error('Word could not be removed from this theme.');
    },

    async deleteThemeAction() {

      const response = await deleteTheme(this.themeId);
      if (response.ok) {
        this.deleted = true;
        await this.$router.push({name: 'themes'});
        return;
      }
      throw new Error('Theme could not be deleted.');
    },

    removeCandidateWord(index, lemma, partOfSpeech) {
      this.$refs.confirmationModal.open({
        title: 'Remove candidate word?',
        message: `Remove “${lemma}” (${partOfSpeech}) from the candidate draft?`,
        confirmLabel: 'Remove candidate',
        pendingLabel: 'Removing…',
        onConfirm: () => this.removeThemeCandidateWord(index, lemma, partOfSpeech)
      });
    },
    async removeThemeCandidateWord(index, lemma, partOfSpeech) {
      let response = await removeCandidateWord(this.themeId, lemma, partOfSpeech);
      if (response.ok) {
        this.candidateWords.splice(index, 1);
        return;
      }
      throw new Error('Candidate word could not be removed.');
    },

    themeContains(wordExplanation) {
      return this.words.some(item => {
        return (
            item.lemma ===
            wordExplanation.lemma &&
            item.explanation.partOfSpeech ===
            wordExplanation.explanation.partOfSpeech
        );
      });
    },

    async pollThemeStatus(terminalStatuses) {
      if (this.polling) {
        return;
      }

      this.polling = true;

      try {
        while (this.polling) {
          await new Promise(resolve => setTimeout(resolve, 3000));
          if (!this.polling) {
            break;
          }

          try {
            const response = await fetchTheme(this.themeId);
            if (!this.polling) {
              break;
            }
            if (!response.ok) {
              this.loadState = 'error';
              this.loadErrorTitle = 'Theme details could not be loaded';
              this.polling = false;
              break;
            }

            const updatedTheme = await response.json();
            if (!this.polling) {
              break;
            }
            this.theme = updatedTheme;
            this.loadState = 'loaded';
            this.loadErrorTitle = '';

            if (terminalStatuses.includes(updatedTheme.status)) {
              const dataLoaded = await this.getData();
              if (!dataLoaded) {
                this.polling = false;
                break;
              }
              if (!this.polling) {
                break;
              }
              if (this.theme.status === updatedTheme.status) {
                break;
              }
            }
          } catch (error) {
            if (!this.polling) {
              break;
            }
            this.loadState = 'error';
            this.loadErrorTitle = 'Theme details could not be loaded';
            console.error('Failed to load theme status:', error);
            this.polling = false;
            break;
          }
        }
      } finally {
        this.polling = false;
      }
    },

    resumeThemePolling() {
      if (this.theme.status === "GENERATING") {
        this.pollThemeStatus(["DRAFT", "DRAFT_FAILED"]);
      } else if (["CONFIRMED", "PROCESSING"].includes(this.theme.status)) {
        this.pollThemeStatus(["READY", "POPULATION_FAILED"]);
      }
    },

    stopThemePolling() {
      this.polling = false;
    }
  },

  async mounted() {
    await this.initialize();
  },

  beforeUnmount() {
    this.stopThemePolling();
  }
};
</script>

<template>

  <div class="d-flex justify-content-start m-4">
    <router-link :to="{name:'themes'}" class="btn btn-secondary">Back</router-link>
  </div>

  <DataState v-if="loadState === 'loading'" state="loading" title="Loading theme details…"/>
  <DataState v-else-if="loadState === 'error'" state="error" :title="loadErrorTitle"/>
  <DataState v-else-if="startingOperation" state="loading"
             :title="startingOperation === 'generation' ? 'Starting word generation…' : 'Starting vocabulary preparation…'"
  />
  <div v-else-if="loadState === 'loaded' || loadState === 'partial'" class="p-4">

    <div class="d-flex justify-content-between align-items-start pb-5">

      <div class="theme-card p-3 rounded w-75">
        <div class="d-flex align-items-center justify-content-between">
          <!-- theme name -->
          <span class="name">{{ theme.name }}</span>
          <!-- theme status -->
          <span v-if="theme.status === 'READY'" class="text-success">
            <i class="bi bi-dot"></i>Ready
          </span>
          <span v-else-if="theme.status.includes('_FAILED')" class="text-danger">
            <i class="bi bi-dot"></i>{{ statusLabels[theme.status] || theme.status }}
          </span>
          <span v-else>
            <i class="bi bi-dot"></i>{{ statusLabels[theme.status] || theme.status }}
          </span>
        </div>
        <!-- words total -->
        <div v-if="isReady" class="my-1">
          <span class="text-muted">
            Words total: {{ theme.wordsTotal }}
          </span>
        </div>
        <div v-if="isDraft" class="my-1">
          <span class="text-muted">
            Candidate words total: {{ candidateWords.length || theme.wordsTotal }}
          </span>
        </div>
      </div>

      <div class="ms-auto">
        <button
            class="btn btn-light dropdown-toggle"
            type="button"
            data-bs-toggle="dropdown"
        >
          Actions
        </button>

        <ul class="dropdown-menu">

          <li v-if="isReady && permissions?.includes('P_MANAGE_LEMMA')">
            <router-link
                :to="{name: 'add-explanation-theme', params: {themeId: this.themeId}}"
                class="dropdown-item"
            >
              Add lemma manually
            </router-link>
          </li>

          <li>
            <a class="dropdown-item" href="#" @click.prevent="openRenameModal">
              Rename
            </a>
          </li>

          <li>
            <a class="dropdown-item" href="#" @click.prevent="">
              <span class="me-1">Print PDF</span>
              <i class="bi bi-file-earmark-pdf"></i>
            </a>
          </li>

          <li>
            <a class="dropdown-item" style="color: firebrick" href="#" @click.prevent="openDeleteModal">
              Delete
            </a>
          </li>

        </ul>
      </div>

    </div>

    <div class="pb-5">
      <div class="d-flex justify-content-end pb-2 border-bottom">
        <small v-if="isEmpty" class="text-muted">
          {{ `Created: ${formatDateTime(theme.createdAt)}` }}
        </small>
        <small v-if="theme.lastModifiedAt" class="text-success">
          {{ `Last Modified: ${formatDateTime(theme.lastModifiedAt)}` }}
        </small>
      </div>
    </div>

    <!-- populated state -->

    <template v-if="isReady && loadState === 'loaded'">

      <search @add-to-vocabulary="handleAddToTheme" :vocab-word-ids="ids"/>
      <wordsheet-table class="pt-5" :items="words">
        <template #actions="{ row }">
          <router-link v-if="permissions?.includes('P_MANAGE_LEMMA')"
                       :to="{name: 'edit-explanation-theme', params: {themeId: this.themeId, wordId: row?.wordId}}"
                       class="btn"
                       title="Edit lemma"
          >
            <i class="bi bi-pencil-square"></i>
          </router-link>
          <button class="btn"
                  @click="removeWordAction(row)"
                  title="Remove"
          >
            <i class="bi bi-x-lg"></i>
          </button>
        </template>
      </wordsheet-table>

    </template>

    <!-- partially loaded state -->
    <template v-else-if="isReady && loadState === 'partial'">
      <DataState state="partial" :title="loadErrorTitle"/>
    </template>

    <!-- empty draft state -->

    <template v-else-if="isEmpty">

      <div class="empty-state">

        <i class="bi bi-stars empty-icon"></i>
        <h5 class="mt-3">
          This theme has no words yet
        </h5>
        <p class="text-muted">
          Generate candidate words for this theme
        </p>

        <div class="d-flex justify-content-between align-items-center gap-2 pt-2">
          <button class="btn btn-primary"
                  @click="generateThemeAction(5)">
            <i class="bi bi-search"></i>
            Get 5 words
          </button>
          <button class="btn btn-primary"
                  @click="generateThemeAction(10)">
            <i class="bi bi-search"></i>
            Get 10 words
          </button>
          <button class="btn btn-primary"
                  @click="generateThemeAction(15)">
            <i class="bi bi-search"></i>
            Get 15 words
          </button>
          <button class="btn btn-danger"
                  :disabled="deleted"
                  @click="openDeleteModal">
            <i class="bi bi-trash"></i>
            Delete
          </button>
        </div>
      </div>

    </template>

    <!-- AI generation -->
    <template v-else-if="isGenerating">
      <div class="empty-state">
        <span
            class="spinner-border"
            aria-label="Generating theme words"
            role="status">
        </span>
        <h5 class="mt-3">
          Generating words...
        </h5>
        <p class="text-muted">
          This may take a few seconds
        </p>
      </div>
    </template>

    <!-- partially loaded state -->
    <template v-else-if="isDraft && loadState === 'loaded'">
      <draft-words
          :words="candidateWords"
          @remove-word="removeCandidateWord"
      />
    </template>

    <!-- partially loaded state -->
    <template v-else-if="isDraft && loadState === 'partial'">
      <DataState state="partial" :title="loadErrorTitle"/>
    </template>

    <!-- confirmed / waiting for service -->
    <template v-else-if="isConfirmed">
      <div class="empty-state">
        <i class="bi bi-check-circle text-success empty-icon"></i>
        <h5 class="mt-3">
          Theme confirmed
        </h5>
        <p class="text-muted">
          Preparation will start soon
        </p>
      </div>
    </template>

    <!-- working process -->
    <template v-else-if="isProcessing">
      <div class="empty-state">
        <span
            class="spinner-border"
            aria-label="Preparing theme vocabulary"
            role="status">
        </span>
        <h5 class="mt-3">
          Processing theme...
        </h5>
        <p class="text-muted">
          <span>
            We are preparing your vocabulary cards
          </span>
          <br>
          <span>
            This may take up to a minute
          </span>
        </p>
      </div>
    </template>

    <template v-else-if="isDraftGenerationFailed">
      <div class="empty-state">
        <i
            class="bi bi-exclamation-octagon text-danger empty-icon">
        </i>
        <h5 class="mt-3">
          Draft generation failed
        </h5>
        <p class="text-muted text-center">
          Candidate words could not be generated. Retry will use the same candidates count.
        </p>
        <div class="d-flex gap-2 mt-2">
          <button
              class="btn btn-primary"
              @click="retryDraftGeneration">
            <i class="bi bi-arrow-clockwise"></i>
            Try again
          </button>
          <button
              class="btn btn-outline-danger"
              @click="openDeleteModal">
            <i class="bi bi-trash"></i>
            Delete
          </button>
        </div>
      </div>
    </template>

    <template v-else-if="isPopulationFailed">
      <div class="empty-state">
        <i class="bi bi-exclamation-octagon text-danger empty-icon"></i>
        <h5 class="mt-3">
          Vocabulary preparation failed
        </h5>
        <p class="text-muted text-center">
          Retry to continue populating this vocabulary.
        </p>
        <div class="d-flex gap-2 mt-2">
          <button class="btn btn-primary" @click="retryPopulation">
            <i class="bi bi-arrow-clockwise"></i>
            Try again
          </button>
          <button class="btn btn-outline-danger" @click="openDeleteModal">
            <i class="bi bi-trash"></i>
            Delete
          </button>
        </div>
      </div>
    </template>

    <!-- action buttons -->

    <div v-if="isReady && loadState === 'loaded'" class="d-flex justify-content-end mt-4">
      <button class="btn btn-danger" :disabled="deleted || confirmed" @click="openDeleteModal">
        <i class="bi bi-trash"></i>
        Delete
      </button>
    </div>

    <div v-if="isDraft && loadState === 'loaded'" class="d-flex justify-content-end gap-2 mt-4">
      <button class="btn btn-primary" :disabled="deleted || confirmed" @click="confirmDraftAction">
        <i class="bi bi-check"></i>
        Confirm
      </button>
      <button class="btn btn-danger" :disabled="deleted || confirmed" @click="openDeleteModal">
        <i class="bi bi-trash"></i>
        Delete
      </button>
    </div>
  </div>

  <RenameModal
      ref="renameModal"
      modal-name="theme"
      :current-name="this.theme.name"
      :on-submit="renameTheme"
  />

  <DeleteModal
      ref="deleteModal"
      modal-name="theme"
      :item-name="theme.name"
      :on-submit="deleteThemeAction"
  />
  <ConfirmationModal ref="confirmationModal"/>
  <InformationModal ref="informationModal"/>

</template>

<style scoped>

.theme-card {
  border-radius: 0.5rem;
  background: lightgrey;
}

.theme-card .name {
  font-size: 1.25rem;
  font-weight: bold;
}

.dropdown-toggle {
  background-color: #f8f9fa;
}

.dropdown-item:hover {
  background-color: #e9ecef;
}

.empty-state {
  min-height: 300px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.empty-icon {
  font-size: 3rem;
}

</style>
