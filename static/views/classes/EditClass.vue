<script>
import {updateClassInfo} from '@/js/classes-api.js';
import ClassInfoForm from "@/components/classes/ClassInfoForm.vue";

export default {
  components: {ClassInfoForm},
  props: ['classInfo'],
  data() {
    return {
      submitState: 'ready',
      errorMessage: ''
    };
  },
  methods: {
    async onUpdate(updatedClassInfo) {
      if (this.submitState === 'saving') return;
      this.submitState = 'saving';
      this.errorMessage = '';
      try {
        const response = await updateClassInfo({classId: this.classInfo.classId, ...updatedClassInfo});
        if (!response.ok) {
          this.errorMessage = 'Class details could not be updated.';
          return;
        }
        this.$emit('success');
      } catch {
        this.errorMessage = 'Class details could not be updated.';
      } finally {
        this.submitState = 'ready';
      }
    }
  },
  emits: ['success']
};
</script>

<template>
  <ClassInfoForm :classInfo="this.classInfo" :pending="submitState === 'saving'" :error-message="errorMessage" @classInfoSubmit="onUpdate"/>
</template>
