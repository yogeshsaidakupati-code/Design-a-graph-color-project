import React, { useEffect, useMemo, useState } from 'react';
import {
  PRESET_GRAPHS,
  generateRandomGraph,
  runBacktrackingColoring,
  runGreedyColoring,
  runWelshPowellColoring,
} from './algorithms/graphColoring';
import Navbar from './components/Navbar';
import HeroSection from './components/HeroSection';
import AboutSection from './components/AboutSection';
import VisualizerSection from './components/VisualizerSection';
import AlgorithmsSection from './components/AlgorithmsSection';
import ApplicationsSection from './components/ApplicationsSection';
import { QuizSection, TutorialModal } from './components/QuizAndTutorial';
import ContactFooter from './components/ContactFooter';

export default function App() {
  const [isDark, setIsDark] = useState(true);
  const [graph, setGraph] = useState(PRESET_GRAPHS[0]);
  const [manualColors, setManualColors] = useState({});
  const [algorithm, setAlgorithm] = useState('greedy');
  const [maxColors, setMaxColors] = useState(3);
  const [algoResult, setAlgoResult] = useState(null);
  const [stepIndex, setStepIndex] = useState(0);
  const [isPlaying, setIsPlaying] = useState(false);
  const [tutorialOpen, setTutorialOpen] = useState(false);

  useEffect(() => {
    document.documentElement.classList.toggle('dark', isDark);
  }, [isDark]);

  const benchmarks = useMemo(
    () => ({
      greedy: runGreedyColoring(graph),
      backtracking: runBacktrackingColoring(graph, maxColors),
      welsh_powell: runWelshPowellColoring(graph),
    }),
    [graph, maxColors]
  );

  useEffect(() => {
    if (!isPlaying || !algoResult) return;
    if (stepIndex >= algoResult.steps.length - 1) {
      setIsPlaying(false);
      return;
    }
    const timer = setTimeout(() => {
      setStepIndex((i) => Math.min(algoResult.steps.length - 1, i + 1));
    }, 750);
    return () => clearTimeout(timer);
  }, [isPlaying, algoResult, stepIndex]);

  const runSelectedAlgorithm = (autoPlay = true) => {
    const result =
      algorithm === 'greedy'
        ? runGreedyColoring(graph)
        : algorithm === 'backtracking'
          ? runBacktrackingColoring(graph, maxColors)
          : runWelshPowellColoring(graph);
    setAlgoResult(result);
    if (!algoResult || stepIndex >= result.steps.length - 1) {
      setStepIndex(0);
    }
    if (autoPlay) setIsPlaying(true);
    return result;
  };

  const handleResetAll = () => {
    setIsPlaying(false);
    setGraph(PRESET_GRAPHS[0]);
    setManualColors({});
    setAlgorithm('greedy');
    setMaxColors(3);
    setAlgoResult(null);
    setStepIndex(0);
  };

  return (
    <div className={`min-h-screen transition-colors ${isDark ? 'cosmic-bg-dark text-slate-100' : 'cosmic-bg-light text-slate-900'}`}>
      <Navbar
        isDark={isDark}
        onToggleTheme={() => setIsDark((d) => !d)}
        onResetAll={handleResetAll}
        onOpenTutorial={() => setTutorialOpen(true)}
      />

      <main>
        <HeroSection isDark={isDark} />
        <AboutSection />
        <VisualizerSection
          graph={graph}
          setGraph={setGraph}
          manualColors={manualColors}
          setManualColors={setManualColors}
          algorithm={algorithm}
          setAlgorithm={setAlgorithm}
          maxColors={maxColors}
          setMaxColors={setMaxColors}
          algoResult={algoResult}
          setAlgoResult={setAlgoResult}
          stepIndex={stepIndex}
          setStepIndex={setStepIndex}
          isPlaying={isPlaying}
          setIsPlaying={setIsPlaying}
          benchmarks={benchmarks}
          onRandomGraph={() => {
            setIsPlaying(false);
            setAlgoResult(null);
            setStepIndex(0);
            setManualColors({});
            setGraph(generateRandomGraph(7));
          }}
          onClearGraph={() => {
            setIsPlaying(false);
            setAlgoResult(null);
            setStepIndex(0);
            setManualColors({});
            setGraph({ name: 'Custom Graph', description: '', vertices: [], edges: [] });
          }}
          onClearColors={() => {
            setIsPlaying(false);
            setAlgoResult(null);
            setStepIndex(0);
            setManualColors({});
          }}
          onRunAlgorithm={runSelectedAlgorithm}
        />
        <AlgorithmsSection
          graph={graph}
          benchmarks={benchmarks}
          maxColors={maxColors}
          onVisualizeAlgorithm={(algoId) => {
            setAlgorithm(algoId);
            const res =
              algoId === 'greedy'
                ? runGreedyColoring(graph)
                : algoId === 'backtracking'
                  ? runBacktrackingColoring(graph, maxColors)
                  : runWelshPowellColoring(graph);
            setAlgoResult(res);
            setStepIndex(0);
            setIsPlaying(true);
            document.getElementById('visualizer')?.scrollIntoView({ behavior: 'smooth' });
          }}
        />
        <ApplicationsSection
          onLoadScenario={(scenarioGraph) => {
            setIsPlaying(false);
            setManualColors({});
            setAlgoResult(null);
            setStepIndex(0);
            setGraph(scenarioGraph);
            document.getElementById('visualizer')?.scrollIntoView({ behavior: 'smooth' });
          }}
        />
        <QuizSection />
        <ContactFooter />
      </main>

      <TutorialModal open={tutorialOpen} onClose={() => setTutorialOpen(false)} />
    </div>
  );
}
