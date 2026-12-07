<script>
import {createVocabulary, fetchUserVocabularies} from "@/js/dictionaries.js";
import {getSharedVocabularies} from '@/js/shared-vocabs-api.js';
import {formatDateTime} from "@/js/utils.js";
import CreateModal from "@/components/modal/CreateVocabulary.vue";
import {getUserClasses} from "@/js/auth-check.js";

export default {
  name: 'AllUserVocabularies',
  components: {
    CreateModal
  },
  data() {
    return {
      activeClass: {},
      vocabularies: [],
      unavailablePictures: {}
    };
  },
  computed: {
    hasVocabs() {
      return this.vocabularies && this.vocabularies.length > 0;
    }
  },
  methods: {
    async fetchActiveClass() {
      const response = await getUserClasses();
      const assignedClasses = await response.json();
      return assignedClasses
          .filter(classInfo => classInfo.isActive);
    },
    async loadAllShared() {
      const myClasses = await this.fetchActiveClass();
      const allDataArrays = await Promise.all(
          myClasses.map(async (myClass) => {
            const res = await getSharedVocabularies(myClass.classId);
            const vocabList = await res.json();
            // inject classId into each element
            return vocabList.map(item => ({
              ...item,
              classId: myClass.classId
            }));
          })
      );
      // flattens [[...], [...], ...] to one []
      return allDataArrays.flat();
    },
    async getData() {
      const response = await fetchUserVocabularies();
      const allOwn = await response.json();
      const allShared = await this.loadAllShared();
      const combined = [...allOwn, ...allShared];
      this.vocabularies = this.sortVocabularies(combined);
    },
    sortVocabularies(vocabList) {
      const fav = vocabList.find(v => v.accessType === 'FAV');
      const rest = vocabList
          .filter(v => v.accessType !== 'FAV')
          .sort((a, b) => new Date(b.updateTime) - new Date(a.updateTime));
      return fav ? [fav, ...rest] : rest;
    },
    formatDateTime,
    getColor(accessType) {
      switch (accessType) {
        case 'FAV':
          return '#fff8d6';
        case 'SHARED':
          return '#e8f5e9';
        default:
          return '#e3f2fd';
      }
    },
    showCreateModal() {
      this.$refs.createModal.open();
    },
    markPictureUnavailable(vocabId) {
      this.unavailablePictures[vocabId] = true;
    },
    async handleCreateVocabulary(name) {
      let response = await createVocabulary(name);

      if (!response.ok) {
        const err = await response.json();
        const error = new Error(err.message);
        Object.assign(error, {status: response.status});
        throw error;
      }
      const created = await response.json();
      this.vocabularies.unshift(created);
    }
  },
  mounted() {
    this.getData();
  }
};
</script>

<template>

  <div class="vocabulary-list p-4">
    <!-- new vocab creation block -->
    <div v-if="hasVocabs === false" class="text-center mt-5">
      <p class="lead">You haven’t created any vocabularies yet.</p>
      <button class="btn btn-outline-primary" @click="showCreateModal">Create Your First Vocabulary</button>
    </div>
    <div v-else class="d-flex justify-content-between align-items-center mb-3">
      <h4 class="mb-0">My Vocabularies</h4>
      <button class="btn btn-sm btn-outline-primary" @click="showCreateModal">
        <i class="bi bi-plus"></i> New Vocabulary
      </button>
    </div>
    <CreateModal ref="createModal" :on-submit="handleCreateVocabulary" modal-name="vocabulary"/>
    <!-- all user own and shared vocabularies -->
    <div
        v-for="vocab in vocabularies"
        :key="vocab.vocabId"
        class="vocab-item p-3 mb-3 rounded shadow-sm"
        :style="{ backgroundColor: getColor(vocab.accessType) }"
    >
      <div class="d-flex justify-content-between align-items-center mb-2 gap-2">
        <div class="d-flex align-items-center gap-2">
          <div v-if="vocab.accessType === 'OWN'" class="vocab-picture">
            <img v-if="vocab.pictureUrl && !unavailablePictures[vocab.vocabId]"
                 :src="vocab.pictureUrl" @error="markPictureUnavailable(vocab.vocabId)" alt="thumbnail">
            <div v-else class="vocab-picture-empty" aria-hidden="true">
              <i class="bi bi-image text-muted"></i>
            </div>
          </div>
          <div>
            <div class="h5 mb-0">
              <span class="me-2">{{ vocab.name }}</span>
              <i v-if="vocab.accessType === 'FAV'" class="bi bi-pin-angle"></i>
            </div>
            <div class="text-muted">{{ vocab.wordsTotal }} words</div>
          </div>
        </div>
        <small class="text-muted">Last Updated: {{ formatDateTime(vocab.updateTime) }}</small>
      </div>
      <div v-if="vocab.className" class="text-muted mb-1">
        {{ vocab.className }} &nbsp;•&nbsp;
      </div>

      <div v-if="vocab.wordsTotal > 0" class="d-flex align-items-center gap-2 mb-2">
        <span class="text-muted">Progress:</span>
        <div class="progress flex-grow-1" style="height: 8px;">
          <div
              class="progress-bar"
              :style="{ width: vocab.learningProgress + '%', backgroundColor: '#3b82f6' }"
              role="progressbar"
              :aria-valuenow="vocab.learningProgress"
              aria-valuemin="0"
              aria-valuemax="100"
          ></div>
        </div>
        <span class="text-muted small" style="min-width: 40px; text-align: right;">
          {{ vocab.learningProgress }}%
        </span>
      </div>

      <div v-if="vocab.accessType === 'FAV' && vocab.wordsTotal > 0" class="d-flex flex-wrap gap-2 mt-2">
        <router-link
            class="btn btn-sm btn-success text-white"
            :to="{ name: 'view-cards', params: { vocabId: vocab.vocabId }}"
            title="View favorite words"
        >
          <i class="bi bi-card-list me-2"></i>
          <span>View Words</span>
        </router-link>
        <router-link
            v-if="vocab.wordsTotal > 0"
            class="btn btn-md btn-success text-white"
            :to="{ name : 'play-game', params: { vocabId: vocab.vocabId }}"
            title="You wanna play? let's play"
        >
          <i :class="['bi', vocab.learningProgress > 0 ? 'bi-repeat' : 'bi-arrow-90deg-right']"></i>
          {{ vocab.learningProgress > 0 ? 'Continue Learning' : 'Start Learning' }}
        </router-link>
      </div>

      <div v-if="vocab.accessType === 'SHARED'" class="d-flex flex-wrap gap-2 mt-2">
        <router-link
            class="btn btn-md btn-success text-white"
            :to="{ name: 'shared-vocabulary-preview', params: { classId: vocab.classId, vocabId: vocab.vocabId }}"
        >
          <i class="bi bi-card-list me-2"></i>
          <span>View Words</span>
        </router-link>
        <router-link
            v-if="vocab.wordsTotal > 0"
            class="btn btn-md btn-success text-white"
            :to="{ name : 'shared-vocabulary-play-game', params: { classId: vocab.classId, vocabId: vocab.vocabId }}"
            title="You wanna play? let's play"
        >
          <i :class="['bi', vocab.learningProgress > 0 ? 'bi-repeat' : 'bi-arrow-90deg-right']"></i>
          {{ vocab.learningProgress > 0 ? 'Continue Learning' : 'Start Learning' }}
        </router-link>
      </div>

      <div v-if="vocab.accessType === 'OWN'" class="d-flex flex-wrap gap-2 mt-2">
        <router-link
            class="btn btn-md btn-success text-white"
            :to="{ name: 'view-cards', params: { vocabId: vocab.vocabId }}"
        >
          <i class="bi bi-card-list me-2"></i>
          <span>View Words</span>
        </router-link>

        <router-link
            v-if="vocab.wordsTotal > 0"
            class="btn btn-md btn-success text-white"
            :to="{ name : 'play-game', params: { vocabId: vocab.vocabId }}"
            title="You wanna play? let's play"
        >
          <i :class="['bi', vocab.learningProgress > 0 ? 'bi-repeat' : 'bi-arrow-90deg-right']"></i>
          {{ vocab.learningProgress > 0 ? 'Continue Learning' : 'Start Learning' }}
        </router-link>
      </div>

    </div>
  </div>
</template>

<style scoped>
.vocab-item {
  transition: background-color 0.2s ease;
}

.vocab-picture {
  position: relative;
  width: 56px;
  height: 56px;
  flex: 0 0 56px;
  overflow: hidden;
  border-radius: .375rem;
}

.vocab-picture img, .vocab-picture-empty {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.vocab-picture-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f1f3f5;
  font-size: 1.25rem;
}

div.progress {
  margin-top: 3px; /* dirty fix to keep centered */
}

</style>
