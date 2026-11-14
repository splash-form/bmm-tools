# Objective

Create a .cfg file facility.

## Detailed Requirement

We want the application to retain information over sessions in a .cfg file. 

## Implementation Strategy

Use the same general approach as for amm-tools, which has its cfg file in ~/.config/splash/awb.cfg. For now, we will use the file bmmwb.cfg, in the same location. The contents of this file need to initially cover:

* locations of BMM repos to be read by the tool
* specific tool execution profiles, i.e. what to run and with what arguments.

The initial 'jobs' that can be executed are 

* compilation - BmmCompiler.loadRepository(<bmm source dir>)
* Antora site publish - AntoraPublisher.publishBmmModels() // uses command line args
* IKM file publish - IkmPublisher.publishBmmModels() // uses command line args

We will leave the current BmmPublisher App.kt as is, but most likely no longer use it. Instead, the BmmWorkbench app will start, read the config file, and then provide UI access.

This will be done as follows:

### BMM repositories

The list of BMM repos ("reference_models" list in the cfg file, see below) will be used to populate a drop down in the toolbar (add to the left of the search text control), which when clicked shows the list of available reference models, using the tags from the cfg file. Use the "current_reference_model" value to select the BMM ot be displayed.

### Job Execution

The various publishing jobs whose config is in the "publishing_profiles" part of the config file will be visually represented in a new window. This would be launch from a new Tools menu item in the main tool, under which an option "Publish ..." will appear. This will bring up a new window, whose construction is approximately as follows:

* menu bar
* tool bar
* main frame
  * left: tree control: contents follows 2 levels of hierarchy under "publishing_profiles" in cfg file, i.e. category: Antora | IKM | ... / <job name>
  * right: 
    * top: set of visual controls corresponding to the possible config items for the job type, plus 'Save' (used to save changes to the job config - will cause a .cfg file save) and 'Execute' (run the publish job with the params) buttons
    * bottom: console showing output when 'Execute' is selected

## Cfg file contents

To persist the relevant config info we need, the file would look as follows:

```json
{
  "logging-level": "warn",
  "reference_models": {
    "splash": "/home/thomas/Splash/splashlang/splashlang-bmm",
    "openehr": "/home/thomas/openEHR/openehr-bmm"
  },
  "current_reference_model": "splash",
  "publishing_profiles": {
    "antora_publisher": {
      "splash-doc": {
        "source": "/home/thomas/Splash/splashlang/splashlang-bmm",
        "output": "/home/thomas/Splash/splashlang/splashlang-doc",
        "bmml-gen": true,
        "compiler-reporting-level": warn
      },
      "openehr-doc": {
        "source_dir": "/home/thomas/openEHR/openehr-bmm",
        "output_dir": "/home/thomas/openEHR/openehr-doc",
        "nav-gen": true,
        "bmml-gen": true
      }
    },
    "ikm_publisher": {
      "karolinska-openehr": {
        "source": "/home/thomas/openEHR/openehr-bmm",
        "output": "/home/thomas/dev/karolinska/CDR-catalyst-internal-sandbox/03-Knowledge-and-Metadata/tirs-ikm-owl/openehr-owl",
        "bmml-gen": true,
        "compiler-reporting-level": error
      }
    }
  }
}
```

## Test data

TBD.

# Testing

TBD
