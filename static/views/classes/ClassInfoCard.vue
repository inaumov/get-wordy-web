<script>
import {dateHappened, formatTimeSlot, getFullDayName} from "@/js/utils.js";
import AddVocabularyModal from "@/components/modal/AddVocabularyModal.vue";

export default {
  components: {
    AddVocabularyModal
  },
  props: {
    pending: {
      type: Boolean,
      default: false
    },
    classInfo: {
      type: Object,
      required: true,
    },
  },
  methods: {
    getFullDayName,
    formatTimeSlot,
    dateHappened,
    editClass() {
      this.$emit('edit', this.classInfo);
    },
    updateActivation() {
      this.$emit('activation', this.classInfo);
    },
    deleteClass() {
      this.$emit('delete', this.classInfo);
    },
    openAddVocabularyModal() {
      this.$refs.addVocabularyModal.open();
    },
    handleVocabularySource(type) {
      switch (type) {
        case 'manually':
          this.$refs.createModal.open();
          break;

        case 'library':
          this.$refs.libraryModal.open();
          break;

        case 'pdf':
          this.$refs.pdfModal.open();
          break;

        case 'youtube':
          this.$refs.youtubeModal.open();
          break;

        case 'external':
          this.$refs.externalModal.open();
          break;
      }
    }
  }
};
</script>

<template>
  <div class="d-flex justify-content-between align-items-start">
    <!-- class info -->
    <div class="class-card p-3 rounded w-75">
      <div class="d-flex align-items-center justify-content-between">
        <span class="name">{{ classInfo.name }}</span>
        <span v-if="classInfo['isActive']" class="text-success">
          <i class="bi bi-dot"></i>Active
        </span>
        <span v-else class="text-danger">
          <i class="bi bi-dot"></i>Inactive
        </span>
      </div>
      <div v-if="classInfo['format']" class="my-1">
        <span class="text-primary-emphasis">{{ classInfo['format'] }}</span>
      </div>
      <div v-if="this.classInfo.scheduleType === 'REPEATABLE'">
        <span class="text-muted" v-for="(timeSlot, index) in this.classInfo.timeSlots" :key="index">
          <strong>{{ getFullDayName(timeSlot.dayOfWeek) }}: </strong>{{ formatTimeSlot(timeSlot) }}
          <i v-if="index < this.classInfo.timeSlots.length - 1" class="bi bi-dot"></i>
        </span>
      </div>
      <div v-if="this.classInfo.scheduleType === 'ONE_TIME'">
        <span class="text-muted">
          <strong>One time activity</strong>: {{ dateHappened(this.classInfo.endDate) }}
        </span>
      </div>
      <p class="class-notes text-muted" v-if="this.classInfo.notes">
        <strong>Notes for student: </strong> {{ this.classInfo.notes }}
      </p>
    </div>
    <!-- actions -->
    <div class="ms-auto">
      <button class="btn btn-light dropdown-toggle" type="button" data-bs-toggle="dropdown">
        Actions
      </button>
      <!-- Class actions -->
      <ul class="dropdown-menu">
        <li>
          <a class="dropdown-item" href="#" :class="{ disabled: pending }" @click.prevent="!pending && editClass()">
            Edit Class
          </a>
        </li>
        <li>
          <a class="dropdown-item" href="#" :class="{ disabled: pending }" @click.prevent="!pending && updateActivation()">
            {{ classInfo.isActive ? 'Disable' : 'Enable' }} Class
          </a>
        </li>
        <li>
          <a class="dropdown-item" style="color: firebrick" href="#" :class="{ disabled: pending }" @click.prevent="!pending && deleteClass()">
            Delete Class
          </a>
        </li>
        <li>
          <hr class="dropdown-divider">
        </li>
        <!-- Vocabulary actions -->
        <li>
          <a class="dropdown-item" href="#" @click.prevent="openAddVocabularyModal">
            Add vocabulary
          </a>
        </li>
      </ul>
    </div>
    <AddVocabularyModal
        ref="addVocabularyModal"
        @select="handleVocabularySource"
    />
  </div>
</template>

<style scoped>
.class-card {
  border-radius: 0.5rem;
  background: lightgrey;
}

.class-card .name {
  font-size: 1.25rem;
  font-weight: bold;
}

.text-success, .text-danger {
  font-size: 0.9rem;
  margin: 0 0.5rem;
}

.dropdown-toggle {
  background-color: #f8f9fa;
}

.dropdown-item:hover {
  background-color: #e9ecef;
}

</style>
