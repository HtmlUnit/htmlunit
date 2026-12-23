# Generates the static HtmlUnit test resources for the Prototype unit tests.
#
# Usage: ruby generate.rb <prototype checkout> <target dir>
#
# The checkout has to be at the release tag and 'rake dist' has to be run
# before (dist/prototype.js is required).
#
# The Prototype test suite uses a small Sinatra server (test/unit/server.rb)
# to render one page per test suite (/test/<suite>) from the erb views.
# This script renders the same pages as static html files (test/<suite>.html
# and test/all.html for all suites)
# and copies all the other files to the place where server.rb serves them.
# The dynamic routes /inspect and /response are implemented as servlets
# in the HtmlUnit test class.

require 'erb'
require 'fileutils'
require 'pathname'

src = Pathname.new(ARGV[0] || abort('prototype checkout missing'))
target = Pathname.new(ARGV[1] || abort('target dir missing'))
unit = src.join('test', 'unit')

FileUtils.mkdir_p(target.join('test'))
FileUtils.mkdir_p(target.join('js', 'tests'))
FileUtils.mkdir_p(target.join('css'))
FileUtils.mkdir_p(target.join('fixtures'))

FileUtils.cp(src.join('dist', 'prototype.js'), target.join('prototype.js'))
FileUtils.cp(Dir[unit.join('static', 'js', '*.js').to_s], target.join('js'))
FileUtils.cp(Dir[unit.join('static', 'css', '*.css').to_s], target.join('css'))
FileUtils.cp(Dir[unit.join('tests', '*.js').to_s], target.join('js', 'tests'))
FileUtils.cp(Dir[unit.join('fixtures', '*').to_s], target.join('fixtures'))

suites = Dir[unit.join('tests', '*.test.js').to_s].map { |f| File.basename(f, '.test.js') }.sort
views = Dir[unit.join('views', 'tests', '*.erb').to_s].map { |f| File.basename(f, '.erb') }

# minimal replacement for the Sinatra view context
class View
  def initialize(unit, views, suites)
    @unit = unit
    @views = views
    @suites = suites
    # the server adds a timestamp to all asset urls; we don't need this
    @unique_asset_string = 'htmlunit'
  end

  def suite_has_html?(suite)
    @views.include?(suite)
  end

  def erb(name, options = {})
    template = ERB.new(File.read(@unit.join('views', "#{name}.erb"), encoding: 'UTF-8'))
    locals = options[:locals] || {}
    b = binding
    locals.each { |k, v| b.local_variable_set(k, v) }
    template.result(b)
  end

  def render
    content = erb(:tests, locals: { suites: @suites })
    with_layout { content }
  end

  # the layout uses 'yield' to include the content
  def with_layout
    layout = ERB.new(File.read(@unit.join('views', 'layout.erb'), encoding: 'UTF-8'))
    suites = @suites
    layout.result(binding)
  end
end

# server.rb delivers the pages (and the scripts) as utf-8; a static file has no
# charset, therefore we add a meta tag (some tests contain non ascii chars)
#
# mocha.run() is called at the end of the body and the tests are started with
# setTimeout(0). Depending on the browser and on the size of the page the first
# tests run before or after DOMContentLoaded/load. The event suite (document.loaded,
# contentLoaded before window load) expects to run after the page is loaded;
# therefore we start mocha from the window load event to get stable results.
START = <<~JS
      Test.setup();
      if (window.mochaPhantomJS) {
        mochaPhantomJS.run();
      } else {
        var runner = mocha.run();
      }

      Test.configureRunner(runner);
JS
START_ON_LOAD = <<~JS
      window.addEventListener('load', function () {
        Test.setup();
        var runner = mocha.run();
        Test.configureRunner(runner);
      });
JS

def write_page(file, html)
  html = html.sub('<head>', "<head>\n  <meta charset=\"utf-8\">")
  start = START.gsub(/^(?=.)/, '    ')
  abort('mocha start not found') unless html.include?(start)
  html = html.sub(start, START_ON_LOAD.gsub(/^(?=.)/, '    '))
  File.write(file, html, encoding: 'UTF-8')
end

# one page per suite (/test/<suite>)
suites.each do |suite|
  write_page(target.join('test', "#{suite}.html"), View.new(unit, views, [suite]).render)
end

# and one page running all suites (/test/)
write_page(target.join('test', 'all.html'), View.new(unit, views, suites).render)

puts suites.join(',')
